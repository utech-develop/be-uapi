package com.unou.presentation.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Reusable programmatic validator. HTTP request bodies should also use Spring's {@code @Valid}. */
@Component
@RequiredArgsConstructor
public class BaseRequestValidator {

    private final Validator validator;

    public <T> T validate(T request) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        return request;
    }
}
