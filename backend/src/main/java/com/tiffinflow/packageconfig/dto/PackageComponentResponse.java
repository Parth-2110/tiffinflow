package com.tiffinflow.packageconfig.dto;

import java.math.BigDecimal;

public record PackageComponentResponse(
        Long id,
        String componentType,
        String name,
        String componentGroup,
        BigDecimal quantity,
        BigDecimal includedQuantity,
        Integer selectionMinimum,
        Integer selectionMaximum,
        BigDecimal extraUnitPrice,
        BigDecimal reductionUnitPrice,
        BigDecimal additionUnitPrice
) {
}