package com.reliaquest.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.reliaquest.api.controller.EmployeeController;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class ApiApplicationTest {

    @Autowired
    ApplicationContext context;

    @Autowired
    EmployeeController employeeController;

    @Autowired
    EmployeeService employeeService;

    @Test
    void contestLoad() {
        assertNotNull(context);
    }

    @Autowired
    void loadEmployeeController() {
        assertNotNull(employeeController);
    }

    void loadEmployeeService() {
        assertNotNull(employeeService);
    }
}
