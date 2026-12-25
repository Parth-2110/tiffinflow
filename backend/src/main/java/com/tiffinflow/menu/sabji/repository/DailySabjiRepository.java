
package com.tiffinflow.menu.sabji.repository;

import com.tiffinflow.menu.sabji.entity.DailySabji;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DailySabjiRepository
        extends JpaRepository<DailySabji, Long> {

    List<DailySabji> findAllByMenuIdOrderByDisplayOrderAscIdAsc(
            Long menuId
    );

    Optional<DailySabji> findByIdAndMenuId(
            Long id,
            Long menuId
    );

    boolean existsByMenuIdAndSabjiNameIgnoreCase(
            Long menuId,
            String sabjiName
    );
}
