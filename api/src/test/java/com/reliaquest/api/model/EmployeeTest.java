package com.reliaquest.api.model;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class EmployeeTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testEmployeeBuilder() {
        // given
        Employee employee = Employee.builder()
                .id("123")
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        // Then
        assertNotNull(employee);
        assertEquals("123", employee.getId());
        assertEquals("John Doe", employee.getName());
        assertEquals(100000, employee.getSalary());
        assertEquals(30, employee.getAge());
        assertEquals("Software Engineer", employee.getTitle());
        assertEquals("john.doe@company.com", employee.getEmail());
    }

    @Test
    void testEmployeeJsonSerialization() throws Exception {
        // given
        Employee employee = Employee.builder()
                .id("123")
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        // when
        String json = objectMapper.writeValueAsString(employee);

        // Then
        assertNotNull(json);
        assertTrue(json.contains("\"id\":\"123\""));
        assertTrue(json.contains("\"employee_name\":\"John Doe\""));
        assertTrue(json.contains("\"employee_salary\":100000"));
        assertTrue(json.contains("\"employee_age\":30"));
        assertTrue(json.contains("\"employee_title\":\"Software Engineer\""));
        assertTrue(json.contains("\"employee_email\":\"john.doe@company.com\""));
    }

    @Test
    void testEmployeeJsonDeserialization() throws Exception {
        // given
        String json =
                "{\"id\":\"123\",\"employee_name\":\"John Doe\",\"employee_salary\":100000,\"employee_age\":30,\"employee_title\":\"Software Engineer\",\"employee_email\":\"john.doe@company.com\"}";

        // when
        Employee employee = objectMapper.readValue(json, Employee.class);

        // Then
        assertNotNull(employee);
        assertEquals("123", employee.getId());
        assertEquals("John Doe", employee.getName());
        assertEquals(100000, employee.getSalary());
        assertEquals(30, employee.getAge());
        assertEquals("Software Engineer", employee.getTitle());
        assertEquals("john.doe@company.com", employee.getEmail());
    }

    @Test
    void testEmployeeEquality() {
        // given
        Employee employee1 = Employee.builder()
                .id("123")
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        Employee employee2 = Employee.builder()
                .id("123")
                .name("John Doe")
                .salary(100000)
                .age(30)
                .title("Software Engineer")
                .email("john.doe@company.com")
                .build();

        // Then
        assertEquals(employee1, employee2);
        assertEquals(employee1.hashCode(), employee2.hashCode());
    }

    @Test
    void testEmployeeSetters() {
        // given
        Employee employee = new Employee();

        // when
        employee.setId("456");
        employee.setName("Jane Smith");
        employee.setSalary(120000);
        employee.setAge(35);
        employee.setTitle("Senior Engineer");
        employee.setEmail("jane.smith@company.com");

        // Then
        assertEquals("456", employee.getId());
        assertEquals("Jane Smith", employee.getName());
        assertEquals(120000, employee.getSalary());
        assertEquals(35, employee.getAge());
        assertEquals("Senior Engineer", employee.getTitle());
        assertEquals("jane.smith@company.com", employee.getEmail());
    }
}
