-- Allow a customer to place multiple separate orders for the same menu.
ALTER TABLE orders
DROP CONSTRAINT uq_orders_customer_menu;