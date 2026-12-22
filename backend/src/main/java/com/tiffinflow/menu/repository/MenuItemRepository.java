
package com.tiffinflow.menu.repository;

import com.tiffinflow.menu.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findAllByMenuIdOrderByDisplayOrderAsc(Long menuId);

    Optional<MenuItem> findByMenuIdAndCatalogItemId(
            Long menuId,
            Long catalogItemId
    );

    boolean existsByMenuIdAndCatalogItemId(
            Long menuId,
            Long catalogItemId
    );
}
