
package com.tiffinflow.packageconfig.controller;

import com.tiffinflow.packageconfig.dto.PackageConfigurationResponse;
import com.tiffinflow.packageconfig.service.PackageConfigurationService;
import com.tiffinflow.packageconfig.service.PackagePriceCalculatorService;
import org.springframework.web.bind.annotation.*;
import com.tiffinflow.packageconfig.dto.PackagePriceCalculationRequest;
import com.tiffinflow.packageconfig.dto.PackagePriceCalculationResponse;
import com.tiffinflow.packageconfig.service.PackagePriceCalculatorService;

@RestController
@RequestMapping("/api/v1/packages")
public class PackageConfigurationController {

    private final PackageConfigurationService packageConfigurationService;

    private final PackagePriceCalculatorService packagePriceCalculatorService;

    public PackageConfigurationController(
            PackageConfigurationService packageConfigurationService,
            PackagePriceCalculatorService packagePriceCalculatorService
    ) {
        this.packageConfigurationService = packageConfigurationService;
        this.packagePriceCalculatorService = packagePriceCalculatorService;
    }

    @GetMapping("/{packageCatalogItemId}/configuration")
    public PackageConfigurationResponse getPackageConfiguration(
            @PathVariable Long packageCatalogItemId
    ) {
        return packageConfigurationService.getConfiguration(
                packageCatalogItemId
        );
    }

    @PostMapping("/{packageCatalogItemId}/calculate")
    public PackagePriceCalculationResponse calculatePackagePrice(
            @PathVariable Long packageCatalogItemId,
            @RequestBody PackagePriceCalculationRequest request
    ) {
        return packagePriceCalculatorService.calculate(
                packageCatalogItemId,
                request
        );
    }
}
