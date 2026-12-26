-- V17: Add order cancellation support

-- Allow CANCELLED as a valid order status.
ALTER TABLE orders
    DROP CONSTRAINT chk_orders_delivery_status;

ALTER TABLE orders
    ADD CONSTRAINT chk_orders_delivery_status
    CHECK (delivery_status IN ('NOT_DELIVERED', 'DELIVERED', 'CANCELLED'));

-- Store cancellation details for audit/history.
ALTER TABLE orders
    ADD COLUMN cancelled_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN cancelled_by_type VARCHAR(20),
    ADD COLUMN cancelled_by_id BIGINT,
    ADD COLUMN cancellation_reason VARCHAR(500);

-- Cancellation metadata must exist only for cancelled orders.
ALTER TABLE orders
    ADD CONSTRAINT chk_orders_cancellation_metadata
    CHECK (
        (
            delivery_status = 'CANCELLED'
            AND cancelled_at IS NOT NULL
            AND cancelled_by_type IS NOT NULL
            AND cancelled_by_type IN ('CUSTOMER', 'ADMIN')
            AND cancelled_by_id IS NOT NULL
            AND cancelled_by_id > 0
        )
        OR
        (
            delivery_status <> 'CANCELLED'
            AND cancelled_at IS NULL
            AND cancelled_by_type IS NULL
            AND cancelled_by_id IS NULL
            AND cancellation_reason IS NULL
        )
    );

-- An optional reason cannot be blank.
ALTER TABLE orders
    ADD CONSTRAINT chk_orders_cancellation_reason
    CHECK (
        cancellation_reason IS NULL
        OR TRIM(cancellation_reason) <> ''
    );

