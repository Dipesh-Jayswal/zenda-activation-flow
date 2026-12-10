package com.zenda.activation.dto;

import com.zenda.activation.entity.ActivationStatus;
import java.time.Instant;

public record ActivationResponse(
        Long activationId,
        Long studentId,
        ActivationStatus status,
        Instant activatedAt,
        String name,
        String message
) {
}
