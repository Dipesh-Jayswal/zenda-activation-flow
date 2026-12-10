package com.zenda.activation.dto;

import com.zenda.activation.entity.ActivationStatus;
import java.time.Instant;

public record DashboardResponse(
        StudentDto student,
        SchoolDto school,
        FeeDetailDto feeDetails,
        ActivationStatus activationStatus,
        Instant activatedAt
) {
}
