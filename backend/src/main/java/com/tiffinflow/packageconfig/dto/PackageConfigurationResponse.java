package com.tiffinflow.packageconfig.dto;

import java.math.BigDecimal;
import java.util.List;

public record PackageConfigurationResponse(
        Long packageCatalogItemId,
        String code,
        String name,
        BigDecimal basePrice,
        List<PackageComponentResponse> components,
        List<PackageExtraResponse> allowedExtras
) {
}