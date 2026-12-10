package com.zenda.activation.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneValidator implements ConstraintValidator<ValidPhone, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // handled by @NotBlank
        }
        return ValidationPatterns.PHONE_PATTERN.matcher(value.trim()).matches();
    }
}
