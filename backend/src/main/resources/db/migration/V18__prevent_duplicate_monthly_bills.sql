
ALTER TABLE bill
    ADD CONSTRAINT uq_bill_customer_period
        UNIQUE (customer_id, period_start, period_end);
