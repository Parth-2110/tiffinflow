package com.tiffinflow.packageconfig.repository;

import com.tiffinflow.packageconfig.entity.PackageAllowedExtra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PackageAllowedExtraRepository
        extends JpaRepository<PackageAllowedExtra, Long> {

    List<PackageAllowedExtra> findAllByPackageCatalogItemId(
            Long packageCatalogItemId
    );
}