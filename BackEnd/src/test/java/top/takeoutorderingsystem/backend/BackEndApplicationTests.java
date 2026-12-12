package top.takeoutorderingsystem.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import top.takeoutorderingsystem.backend.util.JwtUtil;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BackEndApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;

    @Test
    void ordersRequireActiveCustomer() throws Exception {
        mvc.perform(get("/public/orders/1/details")).andExpect(status().isUnauthorized());
        mvc.perform(get("/user/order/select").header("Authorization", "Bearer " + jwt.generateToken("missing")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/order/watch").header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
    }

    @Test
    void corsRejectsUntrustedOrigin() throws Exception {
        mvc.perform(options("/user/info").header("Origin", "https://example.invalid")
                .header("Access-Control-Request-Method", "GET")).andExpect(status().isForbidden());
    }
}
