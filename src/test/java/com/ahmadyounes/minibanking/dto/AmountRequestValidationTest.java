package com.ahmadyounes.minibanking.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AmountRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void rejectsZeroAmount() {
        AmountRequest request = new AmountRequest(BigDecimal.ZERO, "test");

        Set<ConstraintViolation<AmountRequest>> violations = validator.validate(request);

        assertThat(violations).isNotEmpty();
        assertThat(violations.iterator().next().getMessage()).contains("greater than zero");
    }

    @Test
    void rejectsNegativeAmount() {
        AmountRequest request = new AmountRequest(new BigDecimal("-10.00"), "test");

        Set<ConstraintViolation<AmountRequest>> violations = validator.validate(request);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void acceptsValidAmount() {
        AmountRequest request = new AmountRequest(new BigDecimal("25.50"), "test");

        Set<ConstraintViolation<AmountRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }
}
