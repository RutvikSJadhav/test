package com.reliaquest.api.service;

import com.reliaquest.api.exception.EmployeeApiException;
import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final RestTemplate restTemplate;

    @Value("${mock.employee.api.url}")
    private String mockApiUrl;

    public List<Employee> getAllEmployees() {
        log.debug("Fetching all employees from mock API");
        try {
            ResponseEntity<ApiResponse<List<Employee>>> response = restTemplate.exchange(
                    mockApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<List<Employee>>>() {});

            if (response.getBody() != null && response.getBody().getData() != null) {
                log.debug(
                        "Successfully fetched {} employees",
                        response.getBody().getData().size());
                return response.getBody().getData();
            }
            log.warn("Received empty response from mock API");
            return List.of();
        } catch (Exception e) {
            log.error("Error fetching all employees", e);
            throw new EmployeeApiException("Failed to fetch employees", e);
        }
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        log.debug("Searching employees by name: {}", searchString);
        List<Employee> allEmployees = getAllEmployees();
        return allEmployees.stream()
                .filter(emp ->
                        emp.getName() != null && emp.getName().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());
    }

    public Employee getEmployeeById(String id) {
        log.debug("Fetching employee by id: {}", id);
        try {
            String url = mockApiUrl + "/" + id;
            ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<ApiResponse<Employee>>() {});

            if (response.getBody() != null && response.getBody().getData() != null) {
                log.debug("Successfully fetched employee with id: {}", id);
                return response.getBody().getData();
            }
            log.warn("Employee not found with id: {}", id);
            return null;
        } catch (Exception e) {
            log.error("Error fetching employee by id: {}", id, e);
            throw new EmployeeApiException("Failed to fetch employee", e);
        }
    }

    public Integer getHighestSalary() {
        log.debug("Fetching highest salary");
        List<Employee> employees = getAllEmployees();
        return employees.stream()
                .map(Employee::getSalary)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.debug("Fetching top 10 highest earning employee names");
        List<Employee> employees = getAllEmployees();
        return employees.stream()
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(10)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    public Employee createEmployee(CreateEmployeeInput input) {
        log.debug("Creating employee: {}", input.getName());
        try {
            HttpEntity<CreateEmployeeInput> request = new HttpEntity<>(input);
            ResponseEntity<ApiResponse<Employee>> response = restTemplate.exchange(
                    mockApiUrl, HttpMethod.POST, request, new ParameterizedTypeReference<ApiResponse<Employee>>() {});

            if (response.getBody() != null && response.getBody().getData() != null) {
                log.debug(
                        "Successfully created employee: {}",
                        response.getBody().getData().getName());
                return response.getBody().getData();
            }
            log.error("Failed to create employee - empty response");
            throw new EmployeeApiException("Failed to create employee");
        } catch (Exception e) {
            log.error("Error creating employee", e);
            throw new EmployeeApiException("Failed to create employee", e);
        }
    }

    public String deleteEmployeeById(String id) {
        log.debug("Deleting employee by id: {}", id);
        try {
            Employee employee = getEmployeeById(id);
            if (employee == null) {
                log.warn("Cannot delete - employee not found with id: {}", id);
                throw new EmployeeApiException("Employee not found");
            }

            String deleteName = employee.getName();
            HttpEntity<DeleteRequest> request = new HttpEntity<>(new DeleteRequest(deleteName));

            ResponseEntity<ApiResponse<Boolean>> response = restTemplate.exchange(
                    mockApiUrl, HttpMethod.DELETE, request, new ParameterizedTypeReference<ApiResponse<Boolean>>() {});

            if (response.getBody() != null
                    && Boolean.TRUE.equals(response.getBody().getData())) {
                log.debug("Successfully deleted employee: {}", deleteName);
                return deleteName;
            }
            log.error("Failed to delete employee");
            throw new EmployeeApiException("Failed to delete employee");
        } catch (Exception e) {
            log.error("Error deleting employee by id: {}", id, e);
            throw new EmployeeApiException("Failed to delete employee", e);
        }
    }

    private record DeleteRequest(String name) {}
}
