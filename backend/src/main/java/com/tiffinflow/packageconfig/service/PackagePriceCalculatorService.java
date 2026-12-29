
package com.tiffinflow.packageconfig.service;

import com.tiffinflow.catalog.CatalogItem;
import com.tiffinflow.catalog.CatalogItemRepository;
import com.tiffinflow.packageconfig.dto.PackagePriceCalculationRequest;
import com.tiffinflow.packageconfig.dto.PackagePriceCalculationResponse;
import com.tiffinflow.packageconfig.entity.PackageComponent;
import com.tiffinflow.packageconfig.entity.PackageComponentType;
import com.tiffinflow.packageconfig.repository.PackageAllowedExtraRepository;
import com.tiffinflow.packageconfig.repository.PackageComponentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PackagePriceCalculatorService {

    private final CatalogItemRepository catalogItemRepository;
    private final PackageComponentRepository packageComponentRepository;
    private final PackageAllowedExtraRepository packageAllowedExtraRepository;

    public PackagePriceCalculatorService(
            CatalogItemRepository catalogItemRepository,
            PackageComponentRepository packageComponentRepository,
            PackageAllowedExtraRepository packageAllowedExtraRepository
    ) {
        this.catalogItemRepository = catalogItemRepository;
        this.packageComponentRepository = packageComponentRepository;
        this.packageAllowedExtraRepository = packageAllowedExtraRepository;
    }

    @Transactional(readOnly = true)
    public PackagePriceCalculationResponse calculate(
            Long packageId,
            PackagePriceCalculationRequest request
    ) {
        if (request == null) {
            throw badRequest("Price calculation request is required");
        }

        CatalogItem packageItem = catalogItemRepository.findById(packageId)
                .orElseThrow(() -> notFound("Package not found"));

        List<PackageComponent> components =
                packageComponentRepository
                        .findAllByPackageCatalogItemIdOrderByIdAsc(packageId);

        if (components.isEmpty()) {
            throw badRequest("Package configuration is missing");
        }

        BigDecimal chapatiAdjustment = BigDecimal.ZERO;
        BigDecimal extrasTotal = BigDecimal.ZERO;

        List<String> priceDetails = new ArrayList<>();

        // Find the actual Chapati component.
        PackageComponent chapatiRule = components.stream()
                .filter(c -> c.getComponentType() == PackageComponentType.FIXED_ITEM)
                .filter(this::isChapatiComponent)
                .findFirst()
                .orElse(null);

        // Calculate Chapati quantity adjustment.
        if (chapatiRule != null) {

            Integer requestedQuantity = request.chapatiQuantity();

            int selectedQuantity = requestedQuantity == null
                    ? chapatiRule.getIncludedQuantity().intValue()
                    : requestedQuantity;

            if (selectedQuantity < 1) {
                throw badRequest("Minimum Chapati quantity must be 1");
            }

            BigDecimal difference = BigDecimal.valueOf(selectedQuantity)
                    .subtract(chapatiRule.getIncludedQuantity());

            if (difference.signum() < 0) {

                if (chapatiRule.getReductionUnitPrice() == null) {
                    throw badRequest("Chapati reduction is not allowed");
                }

                chapatiAdjustment = difference.abs()
                        .multiply(chapatiRule.getReductionUnitPrice())
                        .negate();

            } else if (difference.signum() > 0) {

                if (chapatiRule.getAdditionUnitPrice() == null) {
                    throw badRequest("Chapati addition is not allowed");
                }

                chapatiAdjustment = difference
                        .multiply(chapatiRule.getAdditionUnitPrice());
            }

            priceDetails.add(
                    "Chapati quantity: " + selectedQuantity
                            + ", adjustment: " + chapatiAdjustment
            );

        } else if (request.chapatiQuantity() != null) {

            throw badRequest(
                    "This package does not contain Chapati and cannot be customized"
            );
        }

        // Validate and calculate allowed extras.
        List<PackagePriceCalculationRequest.ExtraQuantityRequest> extras =
                request.extras() == null ? List.of() : request.extras();

        Set<Long> allowedExtraIds = new HashSet<>(
                packageAllowedExtraRepository
                        .findAllByPackageCatalogItemId(packageId)
                        .stream()
                        .map(extra -> extra.getExtraCatalogItemId())
                        .toList()
        );

        Set<Long> requestedExtraIds = new HashSet<>();

        for (var extraRequest : extras) {
            if (extraRequest.catalogItemId() == null
                    || extraRequest.quantity() == null
                    || extraRequest.quantity() <= 0) {
                throw badRequest(
                        "Extra item ID and positive quantity are required"
                );
            }

            if (!requestedExtraIds.add(extraRequest.catalogItemId())) {
                throw badRequest("Duplicate extra entries are not allowed");
            }

            if (!allowedExtraIds.contains(extraRequest.catalogItemId())) {
                throw badRequest("This extra is not allowed with this package");
            }

            CatalogItem extra = catalogItemRepository
                    .findById(extraRequest.catalogItemId())
                    .orElseThrow(
                            () -> badRequest("Extra catalogue item not found")
                    );

            BigDecimal lineTotal = extra.getUnitPrice()
                    .multiply(BigDecimal.valueOf(extraRequest.quantity()));

            extrasTotal = extrasTotal.add(lineTotal);

            priceDetails.add(
                    extra.getName()
                            + " x " + extraRequest.quantity()
                            + ": " + lineTotal
            );
        }

        BigDecimal basePrice = packageItem.getUnitPrice();

        BigDecimal finalPrice = basePrice
                .add(chapatiAdjustment)
                .add(extrasTotal);

        if (finalPrice.signum() < 0) {
            throw badRequest("Calculated price cannot be negative");
        }

        return new PackagePriceCalculationResponse(
                packageItem.getId(),
                packageItem.getName(),
                basePrice,
                chapatiAdjustment,
                extrasTotal,
                finalPrice,
                priceDetails
        );
    }

    private boolean isChapatiComponent(PackageComponent component) {

        String componentName = component.getComponentName();

        if (componentName != null
                && componentName.toLowerCase().contains("chapati")) {
            return true;
        }

        if (component.getComponentCatalogItemId() == null) {
            return false;
        }

        return catalogItemRepository.findById(
                component.getComponentCatalogItemId()
        ).map(item ->
                item.getName().toLowerCase().contains("chapati")
        ).orElse(false);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
