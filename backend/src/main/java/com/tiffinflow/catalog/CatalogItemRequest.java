
package com.tiffinflow.catalog;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

public record CatalogItemRequest(

        @NotBlank(message = "Item code is required")
        @Size(max = 50, message = "Item code cannot exceed 50 characters")
        String code,

        @NotBlank(message = "Item name is required")
        @Size(max = 150, message = "Item name cannot exceed 150 characters")
        String name,

        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description,

        @NotNull(message = "Item kind is required")
        CatalogItem.ItemKind itemKind,

        @NotNull(message = "Item category is required")
        CatalogItem.ItemCategory itemCategory,

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
        @Digits(integer = 8, fraction = 2,
                message = "Unit price can have at most 8 digits before and 2 digits after the decimal point")
        BigDecimal unitPrice,

        Boolean active

) {}
