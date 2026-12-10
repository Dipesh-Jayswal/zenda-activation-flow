package com.zenda.activation.dto;

import com.zenda.activation.validation.ValidEmailCom;
import com.zenda.activation.validation.ValidName;
import com.zenda.activation.validation.ValidPan;
import com.zenda.activation.validation.ValidPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request payload to activate a student's fee credit line.
 */
public record ActivationRequest(
        @NotNull(message = "Student ID is required")
        @Positive(message = "Student ID must be a positive number")
        Long studentId,

        @Positive(message = "Fee detail ID must be a positive number")
        Long feeDetailId,

        @NotBlank(message = "Name as in PAN Card is required")
        @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
        @ValidName
        String name,

        @NotBlank(message = "Phone number is required")
        @ValidPhone
        String phone,

        @NotBlank(message = "Email is required")
        @ValidEmailCom
        String email,

        @NotBlank(message = "PAN card number is required")
        @ValidPan
        String pan
) {
    public ActivationRequest(Long studentId, String name, String phone, String email, String pan) {
        this(studentId, null, name, phone, email, pan);
    }
}
