package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    @Test
    void getAllEmployees_Success() {
        // Arrange
        List<Employee> employees = Arrays.asList(
                createEmployee("1", "John Doe", 100000, 30, "Engineer"),
                createEmployee("2", "Jane Smith", 120000, 35, "Manager"));

        when(employeeService.getAllEmployees()).thenReturn(employees);

        // Act
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    void getAllEmployees_Exception() {
        // Arrange
        when(employeeService.getAllEmployees()).thenThrow(new RuntimeException("Service error"));

        // Act
        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void getEmployeesByNameSearch_Success() {
        // Arrange
        String searchString = "John";
        List<Employee> employees = Arrays.asList(
                createEmployee("1", "John Doe", 100000, 30, "Engineer"),
                createEmployee("3", "John Smith", 110000, 32, "Developer"));

        when(employeeService.getEmployeesByNameSearch(searchString)).thenReturn(employees);

        // Act
        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(searchString);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(employeeService, times(1)).getEmployeesByNameSearch(searchString);
    }

    @Test
    void getEmployeeById_Success() {
        // Arrange
        String employeeId = "123";
        Employee employee = createEmployee(employeeId, "John Doe", 100000, 30, "Engineer");

        when(employeeService.getEmployeeById(employeeId)).thenReturn(employee);

        // Act
        ResponseEntity<Employee> response = employeeController.getEmployeeById(employeeId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("John Doe", response.getBody().getName());
        verify(employeeService, times(1)).getEmployeeById(employeeId);
    }

    @Test
    void getEmployeeById_NotFound() {
        // Arrange
        String employeeId = "999";
        when(employeeService.getEmployeeById(employeeId)).thenReturn(null);

        // Act
        ResponseEntity<Employee> response = employeeController.getEmployeeById(employeeId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void getHighestSalaryOfEmployees_Success() {
        // Arrange
        Integer highestSalary = 150000;
        when(employeeService.getHighestSalary()).thenReturn(highestSalary);

        // Act
        ResponseEntity<Integer> response = employeeController.getHighestSalaryOfEmployees();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(150000, response.getBody());
        verify(employeeService, times(1)).getHighestSalary();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_Success() {
        // Arrange
        List<String> topEarners = Arrays.asList("Employee1", "Employee2", "Employee3");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topEarners);

        // Act
        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().size());
        verify(employeeService, times(1)).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void createEmployee_Success() {
        // Arrange
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("New Employee");
        input.setSalary(90000);
        input.setAge(28);
        input.setTitle("Junior Developer");

        Employee createdEmployee = createEmployee("new-id", "New Employee", 90000, 28, "Junior Developer");
        when(employeeService.createEmployee(any(CreateEmployeeInput.class))).thenReturn(createdEmployee);

        // Act
        ResponseEntity<Employee> response = employeeController.createEmployee(input);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("New Employee", response.getBody().getName());
        verify(employeeService, times(1)).createEmployee(any(CreateEmployeeInput.class));
    }

    @Test
    void createEmployee_Exception() {
        // Arrange
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("New Employee");
        input.setSalary(90000);
        input.setAge(28);
        input.setTitle("Junior Developer");

        when(employeeService.createEmployee(any(CreateEmployeeInput.class)))
                .thenThrow(new RuntimeException("Service error"));

        // Act
        ResponseEntity<Employee> response = employeeController.createEmployee(input);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void deleteEmployeeById_Success() {
        // Arrange
        String employeeId = "123";
        String employeeName = "John Doe";
        when(employeeService.deleteEmployeeById(employeeId)).thenReturn(employeeName);

        // Act
        ResponseEntity<String> response = employeeController.deleteEmployeeById(employeeId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("John Doe", response.getBody());
        verify(employeeService, times(1)).deleteEmployeeById(employeeId);
    }

    @Test
    void deleteEmployeeById_NotFound() {
        // Arrange
        String employeeId = "999";
        when(employeeService.deleteEmployeeById(employeeId)).thenThrow(new RuntimeException("Employee not found"));

        // Act
        ResponseEntity<String> response = employeeController.deleteEmployeeById(employeeId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void deleteEmployeeById_Exception() {
        // Arrange
        String employeeId = "123";
        when(employeeService.deleteEmployeeById(employeeId)).thenThrow(new RuntimeException("Service error"));

        // Act
        ResponseEntity<String> response = employeeController.deleteEmployeeById(employeeId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }

    private Employee createEmployee(String id, String name, Integer salary, Integer age, String title) {
        return Employee.builder()
                .id(id)
                .name(name)
                .salary(salary)
                .age(age)
                .title(title)
                .email(name.toLowerCase().replace(" ", ".") + "@company.com")
                .build();
    }
}