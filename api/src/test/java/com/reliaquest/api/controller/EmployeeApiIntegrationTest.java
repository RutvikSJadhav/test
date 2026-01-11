package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.CreateEmployeeInput;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAllEmployees() throws Exception {
        mockMvc.perform(get("/api/v1/employee").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetEmployeesByNameSearch() throws Exception {
        mockMvc.perform(get("/api/v1/employee/search/John").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetHighestSalary() throws Exception {
        mockMvc.perform(get("/api/v1/employee/highestSalary").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() throws Exception {
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testCreateEmployee() throws Exception {
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("Test Employee");
        input.setSalary(75000);
        input.setAge(30);
        input.setTitle("Test Engineer");

        String requestBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.employee_name").value("Test Employee"))
                .andExpect(jsonPath("$.employee_salary").value(75000))
                .andExpect(jsonPath("$.employee_age").value(30))
                .andExpect(jsonPath("$.employee_title").value("Test Engineer"));
    }

    @Test
    void testGetEmployeeById_NotFound() throws Exception {
        String nonExistentId = "00000000";

        mockMvc.perform(get("/api/v1/employee/" + nonExistentId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteEmployeeById_NotFound() throws Exception {
        String nonExistentId = "00000000";

        mockMvc.perform(delete("/api/v1/employee/" + nonExistentId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
