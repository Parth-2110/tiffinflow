
package com.tiffinflow.billing.repository;

import com.tiffinflow.billing.entity.PaymentAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentAllocationRepository
        extends JpaRepository<PaymentAllocation, Long> {

    List<PaymentAllocation> findAllByBillId(Long billId);

    List<PaymentAllocation> findAllByPaymentId(Long paymentId);

    @Query("""
            SELECT COALESCE(SUM(pa.allocatedAmount), 0)
            FROM PaymentAllocation pa
            WHERE pa.bill.id = :billId
            """)
    BigDecimal getTotalAllocatedAmountByBillId(
            @Param("billId") Long billId
    );
}
