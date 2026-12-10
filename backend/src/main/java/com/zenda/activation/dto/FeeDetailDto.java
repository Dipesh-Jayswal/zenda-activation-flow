package com.zenda.activation.dto;

import java.math.BigDecimal;

public record FeeDetailDto(
        Long id,
        Long schoolId,
        BigDecimal annualFee,
        String currency,
        BigDecimal interestRate,
        String creditLineLabel,
        String promoHeadline,
        String offerCode,
        String bannerImageUrl,
        boolean active
) {
}
