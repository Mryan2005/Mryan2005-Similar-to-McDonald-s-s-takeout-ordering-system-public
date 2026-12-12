package top.takeoutorderingsystem.backend;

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
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;

    @Autowired EmployeeRepository employees;

    @Test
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
}
