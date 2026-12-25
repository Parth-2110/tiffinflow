package com.tiffinflow.packageconfig.dto;

import java.math.BigDecimal;

public record PackageExtraResponse(
        Long catalogItemId,
        String code,
        String name,
        BigDecimal unitPrice
) {
}