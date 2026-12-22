
package com.tiffinflow.menu.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MenuItemRequest(

        @NotNull(message = "Catalogue item ID is required")
        Long catalogItemId,

        @Min(value = 0, message = "Display order cannot be negative")
        int displayOrder

) {
}
