package com.zenda.activation.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EmailComValidator implements ConstraintValidator<ValidEmailCom, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // handled by @NotBlank
        }
        String trimmed = value.trim();
        return ValidationPatterns.EMAIL_COM_PATTERN.matcher(trimmed).matches() && !trimmed.contains("..");
    }
}
