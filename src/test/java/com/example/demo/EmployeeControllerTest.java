package com.example.demo;

import com.example.demo.Entity.Employee;
import com.example.demo.Service.EmployeeService;
import com.google.gson.Gson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class EmployeeControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static Employee createJohnSmith() {
        return new Employee("John Smith", 28, "MALE", 60000.0);
    }

    private static Employee createJaneDoe() {
        return new Employee("Jane Doe", 22, "FEMALE", 60000.0);
    }

    @BeforeEach
    void cleanEmployees() {
        jdbcTemplate.execute("TRUNCATE TABLE employee");
        jdbcTemplate.execute("ALTER TABLE employee AUTO_INCREMENT = 1");
    }

    @Test
    void should_return_404_when_employee_not_found() throws Exception {
        mockMvc.perform(get("/employees/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_return_all_employee() throws Exception {
        Gson gson = new Gson();
        String employee1 = gson.toJson(new Employee("a",22,"FEMALE",10000.0));
        String employee2 = gson.toJson(new Employee("b",23,"MALE",20000.0));
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(employee1));
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(employee2));
        mockMvc.perform(get("/employees").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void should_return_employee_when_employee_found() throws Exception {
        Gson gson = new Gson();
        String employeeJson = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(employeeJson));
        mockMvc.perform(get("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Smith"))
                .andExpect(jsonPath("$.age").value(28))
                .andExpect(jsonPath("$.gender").value("MALE"))
                .andExpect(jsonPath("$.salary").value(60000.0));
    }

    @Test
    void should_return_male_employee_when_employee_found() throws Exception {
        Gson gson = new Gson();
        String jane = gson.toJson(createJaneDoe());
        String john = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(jane));
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        mockMvc.perform(get("/employees?gender=male")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].name").value("John Smith"))
                .andExpect(jsonPath("$[0].age").value(28))
                .andExpect(jsonPath("$[0].gender").value("MALE"))
                .andExpect(jsonPath("$[0].salary").value(60000.0));
    }

    @Test
    void should_create_employee() throws Exception {
        String requestBody = """
                        {
                            "name": "John Smith",
                            "age": 28,
                            "gender": "MALE",
                            "salary": 60000
                        }
                """;
        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("John Smith"))
                .andExpect(jsonPath("$.age").value(28))
                .andExpect(jsonPath("$.gender").value("MALE"))
                .andExpect(jsonPath("$.salary").value(60000));
    }

    @Test
    void should_return_200_with_empty_body_when_no_employee() throws Exception {
        mockMvc.perform(get("/employees")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void should_return_200_with_employee_list() throws Exception {
        Gson gson = new Gson();
        String john = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        mockMvc.perform(get("/employees")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("John Smith"))
                .andExpect(jsonPath("$[0].age").value(28))
                .andExpect(jsonPath("$[0].gender").value("MALE"))
                .andExpect(jsonPath("$[0].salary").value(60000.0));
    }

    @Test
    void should_status_204_when_delete_employee() throws Exception {
        Gson gson = new Gson();
        String john = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void should_status_200_when_update_employee() throws Exception {
        Gson gson = new Gson();
        String john = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        String requestBody = """
                        {
                            "name": "John Smith",
                            "age": 29,
                            "gender": "MALE",
                            "salary": 65000.0
                        }
                """;
        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.age").value(29))
                .andExpect(jsonPath("$.salary").value(65000.0));
    }

    @Test
    void should_status_200_and_return_paged_employee_list() throws Exception {
        Gson gson = new Gson();
        String john = gson.toJson(createJohnSmith());
        String jane = gson.toJson(createJaneDoe());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(jane));
        }
        mockMvc.perform(get("/employees?page=1&size=5")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void should_set_status_true_when_create_employee() throws Exception {
        String requestBody = """
                        {
                            "name": "John Smith",
                            "age": 28,
                            "gender": "MALE",
                            "salary": 60000
                        }
                """;
        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("John Smith"))
                .andExpect(jsonPath("$.age").value(28))
                .andExpect(jsonPath("$.gender").value("MALE"))
                .andExpect(jsonPath("$.salary").value(60000))
                .andExpect(jsonPath("$.status").value(true));
    }

    @Test
    void should_set_status_false_when_delete_employee() throws Exception {
        Gson gson = new Gson();
        String john = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(false));
    }

    @Test
    void should_throw_exception_when_create_employee_with_null_age() throws Exception {
        String requestBody = """
                {
                    "name": "No Age Employee",
                    "age": null,
                    "gender": "MALE",
                    "salary": 60000
                    }""";
        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_throw_exception_when_create_employee_out_of_age_range() throws Exception {
        String requestBody = """
                {
                    "name": "Old Employee",
                    "age": 70,
                    "gender": "MALE",
                            "salary": 60000
                }""";
        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_throw_exception_when_create_employee_with_low_salary_when_age_larger_than_39() throws Exception {
        String requestBody = """
                {
                    "name": "Low Salary Employee",
                    "age": 40,
                    "gender": "MALE",
                    "salary": 6000
                }""";
        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_throw_exception_when_get_non_exist_resource() throws Exception {
        mockMvc.perform(get("/employees/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_throw_exception_when_delete_non_exist_resource() throws Exception {
        mockMvc.perform(delete("/employees/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_throw_exception_when_update_inactive_employee() throws Exception {
        Gson gson = new Gson();
        String john = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());
        String requestBody = """
                {
                    "name": "John Smith",
                    "age": 29,
                     "gender": "MALE",
                    "salary": 6000
                    }""";
        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_throw_exception_when_delete_inactive_employee() throws Exception {
        Gson gson = new Gson();
        String john = gson.toJson(createJohnSmith());
        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(john));
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isBadRequest());
    }
}
