
-- Chapati quantity is already handled by package customization.
-- Remove the separate Extra Chapati add-on from all three packages.

DELETE FROM package_allowed_extra
WHERE package_catalog_item_id IN (17, 18, 26)
  AND extra_catalog_item_id = 45;
