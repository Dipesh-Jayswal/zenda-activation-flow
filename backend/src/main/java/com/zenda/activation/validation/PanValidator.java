package com.zenda.activation.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PanValidator implements ConstraintValidator<ValidPan, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // handled by @NotBlank
        }
        return ValidationPatterns.PAN_PATTERN.matcher(value.trim()).matches();
    }
}
