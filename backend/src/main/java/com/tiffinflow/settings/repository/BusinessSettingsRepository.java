
package com.tiffinflow.settings.repository;

import com.tiffinflow.settings.BusinessSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessSettingsRepository
        extends JpaRepository<BusinessSettings, Short> {
}
