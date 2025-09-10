package com.example.demo;

import com.example.demo.Controller.CompanyController;
import com.example.demo.Entity.Company;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CompanyControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void cleanCompanies() throws Exception {
        String response = mockMvc.perform(get("/companies").contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        com.google.gson.Gson gson = new com.google.gson.Gson();
        com.example.demo.Entity.Company[] companies = gson.fromJson(response, com.example.demo.Entity.Company[].class);
        for (com.example.demo.Entity.Company c : companies) {
            mockMvc.perform(delete("/companies/" + c.getId()));
        }
    }

    @Test
    void should_return_created_company_when_post_companies() throws Exception {
        String requestBody = """
                {
                    "name": "Spring"
                }
                """;
        mockMvc.perform(post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Spring"));
    }

    @Test
    void should_return_all_companies_when_no_param() throws Exception {
        String requestBody = """
                {
                    "name": "Spring"
                }
                """;
        mockMvc.perform(post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));
        mockMvc.perform(get("/companies").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()" ).value(1));
    }

    @Test
    void should_return_company_when_get_id_found() throws Exception {
        String requestBody = """
                {
                    "name": "Spring"
                }
                """;
        String response = mockMvc.perform(post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andReturn().getResponse().getContentAsString();
        com.google.gson.Gson gson = new com.google.gson.Gson();
        com.example.demo.Entity.Company company = gson.fromJson(response, com.example.demo.Entity.Company.class);
        mockMvc.perform(get("/companies/" + company.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(company.getId()))
                .andExpect(jsonPath("$.name").value(company.getName()));
    }

    @Test
    void should_return_company_when_put_with_id_found() throws Exception {
        String requestBody = """
                {
                    \"name\": \"Spring\"
                }
                """;
        String response = mockMvc.perform(post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andReturn().getResponse().getContentAsString();
        com.google.gson.Gson gson = new com.google.gson.Gson();
        com.example.demo.Entity.Company company = gson.fromJson(response, com.example.demo.Entity.Company.class);
        String updateBody = """
                {
                    "name": "Spring2"
                }
                """;
        mockMvc.perform(put("/companies/" + company.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(company.getId()))
                .andExpect(jsonPath("$.name").value("Spring2"));
    }

    @Test
    void should_return_no_content_when_delete_id_found() throws Exception {
        String requestBody = """
                {
                    "name": "Spring"
                }
                """;
        String response = mockMvc.perform(post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andReturn().getResponse().getContentAsString();
        com.google.gson.Gson gson = new com.google.gson.Gson();
        com.example.demo.Entity.Company company = gson.fromJson(response, com.example.demo.Entity.Company.class);
        mockMvc.perform(delete("/companies/" + company.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    void should_return_truncated_companies_when_page_size_is_limit() throws Exception {
        String requestBody = """
                {
                    "name": "Spring"
                }
                """;
        for (int i = 0; i < 6; i++) {
            mockMvc.perform(post("/companies")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody));
        }
        mockMvc.perform(get("/companies?page=1&size=5")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void should_status_404_when_get_company_by_id_not_found() throws Exception {
        MockHttpServletRequestBuilder request = get("/companies/999")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_status_404_when_put_company_by_id_not_found() throws Exception {
        String requestBody = """
                {
                    "name": "Spring2"
                }
                """;
        MockHttpServletRequestBuilder request = put("/companies/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }
}
