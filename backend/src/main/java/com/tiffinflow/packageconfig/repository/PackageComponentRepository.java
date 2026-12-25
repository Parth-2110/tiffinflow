package com.tiffinflow.packageconfig.repository;

import com.tiffinflow.packageconfig.entity.PackageComponent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PackageComponentRepository
        extends JpaRepository<PackageComponent, Long> {

    List<PackageComponent> findAllByPackageCatalogItemIdOrderByIdAsc(
            Long packageCatalogItemId
    );

    boolean existsByPackageCatalogItemId(Long packageCatalogItemId);
}