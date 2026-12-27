
package com.tiffinflow.billing.repository;

import com.tiffinflow.billing.entity.BillOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillOrderRepository extends JpaRepository<BillOrder, Long> {

    List<BillOrder> findAllByBillId(Long billId);

    boolean existsByOrderId(Long orderId);

}
