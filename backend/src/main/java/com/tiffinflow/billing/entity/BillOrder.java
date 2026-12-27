
package com.tiffinflow.billing.entity;

import com.tiffinflow.order.entity.Order;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "bill_order",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_bill_order_pair",
                        columnNames = {"bill_id", "order_id"}
                )
        }
)
public class BillOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "created_at", nullable = false,
            insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    public BillOrder() {
    }

    public Long getId() {
        return id;
    }

    public Bill getBill() {
        return bill;
    }

    public void setBill(Bill bill) {
        this.bill = bill;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
