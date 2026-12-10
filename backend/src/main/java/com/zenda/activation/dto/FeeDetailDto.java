package com.zenda.activation.dto;

import java.math.BigDecimal;

public record FeeDetailDto(
        Long id,
        BigDecimal annualFee,
        String currency,
        BigDecimal interestRate,
        String creditLineLabel,
        String promoHeadline
) {
}
