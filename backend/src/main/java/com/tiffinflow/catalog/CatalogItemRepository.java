package com.tiffinflow.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CatalogItemRepository
        extends JpaRepository<CatalogItem, Long> {

    Optional<CatalogItem> findByCode(String code);

    boolean existsByCode(String code);

    List<CatalogItem> findAllByActiveTrue();
}