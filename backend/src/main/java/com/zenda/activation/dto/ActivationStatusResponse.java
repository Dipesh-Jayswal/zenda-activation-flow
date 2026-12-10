package com.zenda.activation.dto;

import com.zenda.activation.entity.ActivationStatus;
import java.time.Instant;

public record ActivationStatusResponse(
        Long studentId,
        Long feeDetailId,
        boolean activated,
        ActivationStatus status,
        Instant activatedAt
) {
}
