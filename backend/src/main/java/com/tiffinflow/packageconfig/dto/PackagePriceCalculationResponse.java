
package com.tiffinflow.packageconfig.dto;

import java.math.BigDecimal;
import java.util.List;

public record PackagePriceCalculationResponse(
        Long packageCatalogItemId,
        String packageName,
        BigDecimal basePrice,
        BigDecimal chapatiAdjustment,
        BigDecimal extrasTotal,
        BigDecimal finalPrice,
        List<String> priceDetails
) {
}
