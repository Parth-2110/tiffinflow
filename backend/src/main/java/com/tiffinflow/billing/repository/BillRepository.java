
package com.tiffinflow.billing.repository;

import com.tiffinflow.billing.entity.Bill;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    List<Bill> findAllByCustomerIdOrderByPeriodStartDesc(Long customerId);

    Optional<Bill> findByCustomerIdAndPeriodStartAndPeriodEnd(
            Long customerId,
            LocalDate periodStart,
            LocalDate periodEnd
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM Bill b
            WHERE b.customer.id = :customerId
            ORDER BY b.periodStart ASC, b.id ASC
            """)
    List<Bill> findAllByCustomerIdOldestFirstForUpdate(
            @Param("customerId") Long customerId
    );
}
