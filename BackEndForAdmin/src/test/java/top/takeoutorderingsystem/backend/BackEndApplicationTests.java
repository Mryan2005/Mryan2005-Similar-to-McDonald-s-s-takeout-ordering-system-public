package top.takeoutorderingsystem.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import top.takeoutorderingsystem.backend.util.JwtUtil;
import top.takeoutorderingsystem.backend.pojo.Employee;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BackEndApplicationTests {
    @Autowired ObjectMapper mapper;
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;

    @Autowired EmployeeRepository employees;

    @Test
    @Transactional
    void employeeManagementChecksCurrentDatabaseRole() throws Exception {
        mvc.perform(get("/api/employees")).andExpect(status().isUnauthorized());
        Employee admin = employees.findAll().getFirst();
        String bearer = "Bearer " + jwt.generateEmployeeToken(admin);
        mvc.perform(get("/api/employees").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].password").doesNotExist())
                .andExpect(jsonPath("$.data[0].passSalt").doesNotExist());
        admin.setAdmin(false);
        employees.save(admin);
        mvc.perform(get("/api/employees").header("Authorization", bearer))
                .andExpect(status().isForbidden());
        admin.setDeleted(true);
        employees.save(admin);
        mvc.perform(get("/api/menu/getAll").header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void staffAccountLifecycle() throws Exception {
        String admin = "Bearer " + jwt.generateEmployeeToken(employees.findAll().getFirst());
        String body = """
                {"name":"staff","phone":"10000000003","password":"sample1","region":"CN","language":"zh-CN"}
                """;
        var added = mvc.perform(post("/api/employees/add").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andReturn();
        int id = mapper.readTree(added.getResponse().getContentAsByteArray()).at("/data/id").asInt();
        String login = mapper.writeValueAsString(java.util.Map.of("id", id, "password", "sample1"));
        var result = mvc.perform(post("/auth/employee/login").contentType(MediaType.APPLICATION_JSON).content(login))
                .andExpect(status().isOk()).andReturn();
        String token = "Bearer " + mapper.readTree(result.getResponse().getContentAsByteArray()).at("/data/token").asText();
        mvc.perform(post("/auth/employee/refreshToken").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.token").exists());
        mvc.perform(put("/auth/employee/preferences").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("""
                    {"language":"en-US","region":"US","admin":true}
                    """)).andExpect(status().isOk()).andExpect(jsonPath("$.data.admin").value(false))
                .andExpect(jsonPath("$.data.region").value("US"));
        String reset = login.replace("sample1", "sample2");
        mvc.perform(put("/api/employees/reset-password").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(reset)).andExpect(status().isForbidden());
        mvc.perform(put("/api/employees/reset-password").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(reset)).andExpect(status().isOk());
        mvc.perform(post("/auth/employee/validate-token").header("Authorization", token))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/employee/login").contentType(MediaType.APPLICATION_JSON).content(reset))
                .andExpect(status().isOk());
    }

    @Autowired top.takeoutorderingsystem.backend.repository.OrderRepository orders;

    @Test
    void paymentAndFulfilmentMustBeOrdered() throws Exception {
        String admin = "Bearer " + jwt.generateEmployeeToken(employees.findAll().getFirst());
        var order = new top.takeoutorderingsystem.backend.pojo.Order();
        order.setIsPaid(false);
        order.setStatus("pending");
        orders.save(order);
        String url = "/api/orders/" + order.getId() + "/status";
        mvc.perform(put(url).header("Authorization", admin).contentType(MediaType.TEXT_PLAIN).content("confirmed"))
                .andExpect(status().isConflict());
        String payment = "/api/orders/" + order.getId() + "/payment";
        mvc.perform(put(payment).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON).content("true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.isPaid").value(true));
        mvc.perform(put(payment).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON).content("true"))
                .andExpect(status().isConflict());
        for (String state : java.util.List.of("confirmed", "preparing", "delivering", "completed")) {
            mvc.perform(put(url).header("Authorization", admin).contentType(MediaType.TEXT_PLAIN).content(state))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(state));
        }
        mvc.perform(put(url).header("Authorization", admin).contentType(MediaType.TEXT_PLAIN).content("cancelled"))
                .andExpect(status().isConflict());
    }

    @Test
    void catalogEditsPreserveMetadataAndMissingIdsAreRejected() throws Exception {
        String admin = "Bearer " + jwt.generateEmployeeToken(employees.findAll().getFirst());
        String dish = """
                {"name":"Rice","price":5,"originalPrice":7,"count":8,"isFeatured":true}
                """;
        var result = mvc.perform(post("/api/menu/add").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(dish))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.createdAt").exists()).andExpect(jsonPath("$.data.originalPrice").value(7)).andReturn();
        var saved = mapper.readTree(result.getResponse().getContentAsByteArray()).get("data");
        String edit = """
                {"id":%d,"name":"Rice","price":6}
                """;
        mvc.perform(put("/api/menu/update").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(edit.formatted(saved.get("id").asInt())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.count").value(8))
                .andExpect(jsonPath("$.data.isFeatured").value(true))
                .andExpect(jsonPath("$.data.createdAt").value(saved.get("createdAt").asText()));
        mvc.perform(put("/api/menu/update").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(edit.formatted(-1)))
                .andExpect(status().isNotFound());
        var combo = mvc.perform(post("/api/combos/add").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Lunch","price":8,"items":["Rice","Tea"]}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.createdAt").exists()).andReturn();
        String url = "/api/combos/" + mapper.readTree(combo.getResponse().getContentAsByteArray()).get("id").asInt();
        mvc.perform(put(url).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                .content(dish)).andExpect(status().isOk()).andExpect(jsonPath("$.items[1]").value("Tea"));
        mvc.perform(get(url).header("Authorization", admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0]").value("Rice")).andExpect(jsonPath("$.isAvailable").value(true));
    }

    @Test
    @Transactional
    void salesIncludeOnlyPaidCompletionsInHalfOpenDay() {
        var day = java.time.LocalDate.of(2026, 1, 15).atStartOfDay();
        for (int i = 0; i < 6; i++) {
            var order = new top.takeoutorderingsystem.backend.pojo.Order();
            order.setStatus(i == 5 ? "cancelled" : "completed");
            order.setIsPaid(i != 4);
            order.setTotalPrice(new java.math.BigDecimal("1.23"));
            order.setUpdatedAt(switch (i) {
                case 0 -> day.minusSeconds(1);
                case 1 -> day;
                case 2 -> day.plusDays(1).minusSeconds(1);
                case 3 -> day.plusDays(1);
                default -> day.plusHours(1);
            });
            orders.save(order);
        }
        var total = orders.salesBetween(day, day.plusDays(1)).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(new java.math.BigDecimal("2.46"), total);
    }
}
