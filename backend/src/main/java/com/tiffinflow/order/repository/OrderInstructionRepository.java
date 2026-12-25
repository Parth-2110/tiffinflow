package com.tiffinflow.order.repository;

import com.tiffinflow.order.entity.OrderInstruction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderInstructionRepository
        extends JpaRepository<OrderInstruction, Long> {

    List<OrderInstruction> findAllByOrderId(Long orderId);
}