package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.exception.EmployeeApiException;
import com.reliaquest.api.model.ApiResponse;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeService employeeService;

    private static final String MOCK_API_URL = "http://localhost:8112/api/v1/employee";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(employeeService, "mockApiUrl", MOCK_API_URL);
    }

    @Test
    void getAllEmployees_Success() {
        // Arrange
        List<Employee> employees = Arrays.asList(
                createEmployee("1", "John Doe", 100000, 30, "Engineer"),
                createEmployee("2", "Jane Smith", 120000, 35, "Manager"));

        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employees);
        apiResponse.setStatus("Successfully processed request.");

        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("Jane Smith", result.get(1).getName());
        verify(restTemplate, times(1))
                .exchange(eq(MOCK_API_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class));
    }

    @Test
    void getAllEmployees_EmptyResponse() {
        // Arrange
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(null);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getAllEmployees();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getEmployeesByNameSearch_Success() {
        // Arrange
        List<Employee> employees = Arrays.asList(
                createEmployee("1", "John Doe", 100000, 30, "Engineer"),
                createEmployee("2", "Jane Smith", 120000, 35, "Manager"),
                createEmployee("3", "John Smith", 110000, 32, "Developer"));

        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employees);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        List<Employee> result = employeeService.getEmployeesByNameSearch("John");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(e -> e.getName().contains("John")));
    }

    @Test
    void getEmployeeById_Success() {
        // Arrange
        String employeeId = "123";
        Employee employee = createEmployee(employeeId, "John Doe", 100000, 30, "Engineer");

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(employee);
        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL + "/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        Employee result = employeeService.getEmployeeById(employeeId);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals(employeeId, result.getId());
    }

    @Test
    void getEmployeeById_NotFound() {
        // Arrange
        String employeeId = "999";
        when(restTemplate.exchange(
                        eq(MOCK_API_URL + "/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        // Act & Assert
        assertThrows(EmployeeApiException.class, () -> employeeService.getEmployeeById(employeeId));
    }

    @Test
    void getHighestSalary_Success() {
        // Arrange
        List<Employee> employees = Arrays.asList(
                createEmployee("1", "John Doe", 100000, 30, "Engineer"),
                createEmployee("2", "Jane Smith", 150000, 35, "Manager"),
                createEmployee("3", "Bob Johnson", 120000, 32, "Developer"));

        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employees);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        Integer result = employeeService.getHighestSalary();

        // Assert
        assertNotNull(result);
        assertEquals(150000, result);
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_Success() {
        // Arrange
        List<Employee> employees = Arrays.asList(
                createEmployee("1", "Employee1", 100000, 30, "Engineer"),
                createEmployee("2", "Employee2", 200000, 35, "Manager"),
                createEmployee("3", "Employee3", 150000, 32, "Developer"),
                createEmployee("4", "Employee4", 180000, 28, "Architect"),
                createEmployee("5", "Employee5", 120000, 33, "Analyst"));

        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>();
        apiResponse.setData(employees);
        ResponseEntity<ApiResponse<List<Employee>>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL), eq(HttpMethod.GET), isNull(), any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        // Assert
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals("Employee2", result.get(0)); // Highest salary
        assertEquals("Employee4", result.get(1));
        assertEquals("Employee3", result.get(2));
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

        ApiResponse<Employee> apiResponse = new ApiResponse<>();
        apiResponse.setData(createdEmployee);
        ResponseEntity<ApiResponse<Employee>> responseEntity = new ResponseEntity<>(apiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(responseEntity);

        // Act
        Employee result = employeeService.createEmployee(input);

        // Assert
        assertNotNull(result);
        assertEquals("New Employee", result.getName());
        assertEquals(90000, result.getSalary());
        verify(restTemplate, times(1))
                .exchange(
                        eq(MOCK_API_URL),
                        eq(HttpMethod.POST),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class));
    }

    @Test
    void deleteEmployeeById_Success() {
        // Arrange
        String employeeId = "123";
        Employee employee = createEmployee(employeeId, "John Doe", 100000, 30, "Engineer");

        ApiResponse<Employee> getApiResponse = new ApiResponse<>();
        getApiResponse.setData(employee);
        ResponseEntity<ApiResponse<Employee>> getResponseEntity = new ResponseEntity<>(getApiResponse, HttpStatus.OK);

        ApiResponse<Boolean> deleteApiResponse = new ApiResponse<>();
        deleteApiResponse.setData(true);
        ResponseEntity<ApiResponse<Boolean>> deleteResponseEntity =
                new ResponseEntity<>(deleteApiResponse, HttpStatus.OK);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL + "/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(getResponseEntity);

        when(restTemplate.exchange(
                        eq(MOCK_API_URL),
                        eq(HttpMethod.DELETE),
                        any(HttpEntity.class),
                        any(ParameterizedTypeReference.class)))
                .thenReturn(deleteResponseEntity);

        // Act
        String result = employeeService.deleteEmployeeById(employeeId);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result);
    }

    @Test
    void deleteEmployeeById_EmployeeNotFound() {
        // Arrange
        String employeeId = "999";
        when(restTemplate.exchange(
                        eq(MOCK_API_URL + "/" + employeeId),
                        eq(HttpMethod.GET),
                        isNull(),
                        any(ParameterizedTypeReference.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        // Act & Assert
        assertThrows(EmployeeApiException.class, () -> employeeService.deleteEmployeeById(employeeId));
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
