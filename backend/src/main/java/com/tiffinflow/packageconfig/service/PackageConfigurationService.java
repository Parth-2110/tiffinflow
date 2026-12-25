package com.tiffinflow.packageconfig.service;

import com.tiffinflow.catalog.CatalogItem;
import com.tiffinflow.catalog.CatalogItemRepository;
import com.tiffinflow.packageconfig.dto.PackageComponentResponse;
import com.tiffinflow.packageconfig.dto.PackageConfigurationResponse;
import com.tiffinflow.packageconfig.dto.PackageExtraResponse;
import com.tiffinflow.packageconfig.entity.PackageAllowedExtra;
import com.tiffinflow.packageconfig.entity.PackageComponent;
import com.tiffinflow.packageconfig.entity.PackageComponentType;
import com.tiffinflow.packageconfig.repository.PackageAllowedExtraRepository;
import com.tiffinflow.packageconfig.repository.PackageComponentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tiffinflow.packageconfig.repository.PackageComponentRepository;
import com.tiffinflow.packageconfig.repository.PackageAllowedExtraRepository;

import java.util.List;

@Service
public class PackageConfigurationService {

    private final CatalogItemRepository catalogItemRepository;
    private final PackageComponentRepository packageComponentRepository;
    private final PackageAllowedExtraRepository packageAllowedExtraRepository;

    public PackageConfigurationService(
            CatalogItemRepository catalogItemRepository,
            PackageComponentRepository packageComponentRepository,
            PackageAllowedExtraRepository packageAllowedExtraRepository
    ) {
        this.catalogItemRepository = catalogItemRepository;
        this.packageComponentRepository = packageComponentRepository;
        this.packageAllowedExtraRepository = packageAllowedExtraRepository;
    }

    @Transactional(readOnly = true)
    public PackageConfigurationResponse getConfiguration(Long packageCatalogItemId) {

        CatalogItem packageItem = catalogItemRepository.findById(packageCatalogItemId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Package catalogue item not found: " + packageCatalogItemId
                ));

        List<PackageComponentResponse> components =
                packageComponentRepository
                        .findAllByPackageCatalogItemIdOrderByIdAsc(packageCatalogItemId)
                        .stream()
                        .map(this::toComponentResponse)
                        .toList();

        List<PackageExtraResponse> extras =
                packageAllowedExtraRepository
                        .findAllByPackageCatalogItemId(packageCatalogItemId)
                        .stream()
                        .map(this::toExtraResponse)
                        .toList();

        return new PackageConfigurationResponse(
                packageItem.getId(),
                packageItem.getCode(),
                packageItem.getName(),
                packageItem.getUnitPrice(),
                components,
                extras
        );
    }

    private PackageComponentResponse toComponentResponse(
            PackageComponent component
    ) {
        String componentName;

        if (component.getComponentType() == PackageComponentType.MENU_SELECTION) {
            componentName = component.getComponentGroup();
        } else if (component.getComponentCatalogItemId() != null) {
            CatalogItem item = catalogItemRepository
                    .findById(component.getComponentCatalogItemId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Configured component catalogue item not found"
                    ));

            componentName = item.getName();
        } else {
            componentName = component.getComponentName();
        }

        return new PackageComponentResponse(
                component.getId(),
                component.getComponentType().name(),
                componentName,
                component.getComponentGroup(),
                component.getQuantity(),
                component.getIncludedQuantity(),
                component.getSelectionMinimum(),
                component.getSelectionMaximum(),
                component.getExtraUnitPrice(),
                component.getReductionUnitPrice(),
                component.getAdditionUnitPrice()
        );
    }

    private PackageExtraResponse toExtraResponse(PackageAllowedExtra allowedExtra) {

        CatalogItem extra = catalogItemRepository
                .findById(allowedExtra.getExtraCatalogItemId())
                .orElseThrow(() -> new IllegalStateException(
                        "Configured extra catalogue item not found"
                ));

        return new PackageExtraResponse(
                extra.getId(),
                extra.getCode(),
                extra.getName(),
                extra.getUnitPrice()
        );
    }
}