
package com.tiffinflow.billing.repository;

import com.tiffinflow.billing.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByCustomerIdOrderByPaymentDateDesc(Long customerId);

    List<Payment> findAllByPaymentDateGreaterThanEqualAndPaymentDateLessThanOrderByPaymentDateAsc(
            Instant startDate,
            Instant endDate
    );
}
