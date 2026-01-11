package com.reliaquest.api.model;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateEmployeeInputTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testValidCreateEmployeeInput() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(100000);
        input.setAge(30);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertTrue(violations.isEmpty());
    }

    @Test
    void testBlankName() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("");
        input.setSalary(100000);
        input.setAge(30);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void testNullName() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName(null);
        input.setSalary(100000);
        input.setAge(30);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    void testNegativeSalary() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(-1000);
        input.setAge(30);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("salary")));
    }

    @Test
    void testZeroSalary() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(0);
        input.setAge(30);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("salary")));
    }

    @Test
    void testAgeBelowMinimum() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(100000);
        input.setAge(15);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("age")));
    }

    @Test
    void testAgeAboveMaximum() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(100000);
        input.setAge(76);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("age")));
    }

    @Test
    void testMinimumValidAge() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(100000);
        input.setAge(16);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertTrue(violations.isEmpty());
    }

    @Test
    void testMaximumValidAge() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(100000);
        input.setAge(75);
        input.setTitle("Software Engineer");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertTrue(violations.isEmpty());
    }

    @Test
    void testBlankTitle() {
        // given
        CreateEmployeeInput input = new CreateEmployeeInput();
        input.setName("John Doe");
        input.setSalary(100000);
        input.setAge(30);
        input.setTitle("");

        // when
        Set<ConstraintViolation<CreateEmployeeInput>> violations = validator.validate(input);

        // then
        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("title")));
    }
}
