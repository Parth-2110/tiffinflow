package com.tiffinflow.packageconfig.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "package_component")
public class PackageComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "package_catalog_item_id", nullable = false)
    private Long packageCatalogItemId;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false)
    private PackageComponentType componentType;

    @Column(name = "component_catalog_item_id")
    private Long componentCatalogItemId;

    @Column(name = "component_name")
    private String componentName;

    @Column(name = "component_group")
    private String componentGroup;

    @Column(nullable = false)
    private BigDecimal quantity;

    @Column(name = "included_quantity", nullable = false)
    private BigDecimal includedQuantity;

    @Column(name = "max_selections")
    private Integer maxSelections;

    @Column(name = "extra_unit_price")
    private BigDecimal extraUnitPrice;

    @Column(name = "selection_minimum")
    private Integer selectionMinimum;

    @Column(name = "selection_maximum")
    private Integer selectionMaximum;

    @Column(name = "reduction_unit_price")
    private BigDecimal reductionUnitPrice;

    @Column(name = "addition_unit_price")
    private BigDecimal additionUnitPrice;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected PackageComponent() {
    }

    public Long getId() {
        return id;
    }

    public Long getPackageCatalogItemId() {
        return packageCatalogItemId;
    }

    public PackageComponentType getComponentType() {
        return componentType;
    }

    public Long getComponentCatalogItemId() {
        return componentCatalogItemId;
    }

    public String getComponentName() {
        return componentName;
    }

    public String getComponentGroup() {
        return componentGroup;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getIncludedQuantity() {
        return includedQuantity;
    }

    public Integer getMaxSelections() {
        return maxSelections;
    }

    public BigDecimal getExtraUnitPrice() {
        return extraUnitPrice;
    }

    public Integer getSelectionMinimum() {
        return selectionMinimum;
    }

    public Integer getSelectionMaximum() {
        return selectionMaximum;
    }

    public BigDecimal getReductionUnitPrice() {
        return reductionUnitPrice;
    }

    public BigDecimal getAdditionUnitPrice() {
        return additionUnitPrice;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}