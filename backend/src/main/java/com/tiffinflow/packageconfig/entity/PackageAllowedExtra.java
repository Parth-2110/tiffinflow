package com.tiffinflow.packageconfig.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(
        name = "package_allowed_extra",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_package_allowed_extra",
                        columnNames = {
                                "package_catalog_item_id",
                                "extra_catalog_item_id"
                        }
                )
        }
)
public class PackageAllowedExtra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "package_catalog_item_id", nullable = false)
    private Long packageCatalogItemId;

    @Column(name = "extra_catalog_item_id", nullable = false)
    private Long extraCatalogItemId;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected PackageAllowedExtra() {
    }

    public Long getId() {
        return id;
    }

    public Long getPackageCatalogItemId() {
        return packageCatalogItemId;
    }

    public Long getExtraCatalogItemId() {
        return extraCatalogItemId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}