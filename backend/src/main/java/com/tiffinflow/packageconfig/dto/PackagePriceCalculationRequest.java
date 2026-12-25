
package com.tiffinflow.packageconfig.dto;

import java.util.List;

public record PackagePriceCalculationRequest(
        Integer chapatiQuantity,
        List<ExtraQuantityRequest> extras
) {
    public record ExtraQuantityRequest(
            Long catalogItemId,
            Integer quantity
    ) {
    }
}
