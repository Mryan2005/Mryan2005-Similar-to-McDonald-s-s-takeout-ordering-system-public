package top.takeoutorderingsystem.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.mockito.ArgumentCaptor;
import top.takeoutorderingsystem.backend.pojo.Combo;
import top.takeoutorderingsystem.backend.repository.ComboRepository;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BackEndApplicationTests {
    @Autowired ObjectMapper mapper;
    @Autowired MockMvc mvc;
    @MockitoBean JavaMailSenderImpl mail;
    @Autowired ComboRepository combos;

    @Test
    void ordersRequireActiveCustomer() throws Exception {
        mvc.perform(get("/public/orders/1/details")).andExpect(status().isUnauthorized());
        mvc.perform(get("/user/order/select").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/order/watch").header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
    }

    @Test
    void corsRejectsUntrustedOrigin() throws Exception {
        mvc.perform(options("/user/info").header("Origin", "https://example.invalid")
                .header("Access-Control-Request-Method", "GET")).andExpect(status().isForbidden());
    }

    private String register(String name, String phone) throws Exception {
        String json = mapper.writeValueAsString(java.util.Map.of("phone", phone, "username", name,
                "email", name + "@example.org", "password", "sample1"));
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(200));
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
        var result = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.UserClass.password").doesNotExist())
                .andReturn();
        return "Bearer " + mapper.readTree(result.getResponse().getContentAsByteArray()).at("/data/token").asText();
    }

    @Test
    void resetCodeWorksOnceAndInvalidatesOldSession() throws Exception {
        String token = register("case1", "10000000001");
        mvc.perform(post("/auth/sendVerificationCode").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(java.util.Map.of("email", "CASE1@example.org")))).andExpect(status().isOk());
        var sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(sent.capture());
        String code = sent.getValue().getText().split(" ")[1].substring(0, 6);
        String reset = mapper.writeValueAsString(java.util.Map.of("email", "case1@example.org",
                "code", code, "newPassword", "sample2"));
        mvc.perform(post("/auth/reset-password").contentType(MediaType.APPLICATION_JSON).content(reset))
                .andExpect(status().isOk());
        mvc.perform(post("/auth/reset-password").contentType(MediaType.APPLICATION_JSON).content(reset))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/user/info").header("Authorization", token)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(java.util.Map.of("phone","10000000001","password","sample2"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.token").exists());
    }

    @Test
    void mixedOrderReceiptAndPayment() throws Exception {
        String bearer = register("case2", "10000000002");
        String other = register("case3", "10000000003");
        Combo combo = new Combo();
        combo.setIsAvailable(true);
        combo.setPrice(java.math.BigDecimal.TEN);
        combo.setName("Lunch");
        combos.save(combo);
        String request = """
            {"items":[{"productId":1,"productType":"single","quantity":1},
                      {"productId":%d,"productType":"combo","quantity":2}]}
            """.formatted(combo.getId());
        var result = mvc.perform(post("/public/orders/create").header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.totalPrice").value(29.99)).andReturn();
        int id = mapper.readTree(result.getResponse().getContentAsByteArray()).at("/data/id").asInt();
        combos.deleteById(combo.getId());
        String url = "/public/orders/" + id;
        mvc.perform(get(url).header("Authorization", other)).andExpect(status().isNotFound());
        mvc.perform(get(url + "/details").header("Authorization", bearer))
                .andExpect(jsonPath("$[1].menuItem.name").value("Lunch"));
        String payment = """
            {"orderId":%d,"paymentMethod":"支付宝"}
            """.formatted(id);
        mvc.perform(put("/order/pay").header("Authorization", other).contentType(MediaType.APPLICATION_JSON)
                .content(payment)).andExpect(status().isNotFound());
        mvc.perform(put("/order/pay").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
                .content(payment)).andExpect(status().isOk());
        mvc.perform(put("/order/pay").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
                .content(payment)).andExpect(status().isConflict());
        mvc.perform(get(url).header("Authorization", bearer)).andExpect(status().isOk())
                .andExpect(jsonPath("$.order.isPaid").value(true))
                .andExpect(jsonPath("$.order.paymentMethod").value("支付宝"));
        mvc.perform(get("/user/order/select").header("Authorization", bearer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].orderItems.length()").value(2));
    }

    @Test
    void androidAndUniAppShareCredentialsAfterPasswordChange() throws Exception {
        String android = """
                {"username":"mobile","phone":"10000000004","password":"mobilePass","plainPassword":true}
                """;
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(android))
                .andExpect(status().isOk());
        String oldHash = org.springframework.util.DigestUtils.md5DigestAsHex("mobilePass".getBytes());
        String newHash = org.springframework.util.DigestUtils.md5DigestAsHex("newMobilePass".getBytes());
        var login = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(
                mapper.writeValueAsString(java.util.Map.of("phone", "10000000004", "password", oldHash))))
                .andExpect(status().isOk()).andReturn();
        String token = "Bearer " + mapper.readTree(login.getResponse().getContentAsByteArray()).at("/data/token").asText();
        mvc.perform(put("/user/change-password").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(java.util.Map.of("oldPassword", oldHash, "newPassword", newHash))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(200));
        mvc.perform(get("/user/info").header("Authorization", token)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(android))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(android.replace("mobilePass", "newMobilePass"))).andExpect(status().isOk());
    }

    @Test
    void comboContentsSupportExistingAndNewRecords() throws Exception {
        Combo combo = new Combo();
        combo.setIsAvailable(true);
        combo.setPrice(java.math.BigDecimal.TEN);
        combo.setName("Meal");
        combo.setLegacyItems("tea, pie");
        combo = combos.save(combo);
        mvc.perform(get("/public/products/combos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.name == 'Meal')].items[1]").value("pie"));
        combo.setItems(java.util.List.of("juice", "sandwich"));
        combos.save(combo);
        mvc.perform(get("/public/products/combos")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.name == 'Meal')].items[0]").value("juice"));
        combos.deleteById(combo.getId());
    }
}
