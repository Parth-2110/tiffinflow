
-- V11: Seed TiffinFlow's actual food catalogue.
-- Prices are in INR. Daily menu availability is managed separately.

INSERT INTO catalog_item
(code, name, description, item_kind, item_category, unit_price, is_active)
VALUES
    ('FULL_TIFFIN', 'Full Tiffin', NULL, 'MAIN', 'PACKAGE', 100.00, TRUE),
    ('HALF_TIFFIN', 'Half Tiffin', NULL, 'MAIN', 'PACKAGE', 80.00, TRUE),
    ('DAL_RICE', 'Dal Rice', NULL, 'MAIN', 'MAIN_DISH', 65.00, TRUE),
    ('ALOO_PARATHA', 'Aloo Paratha', NULL, 'MAIN', 'ROTI', 60.00, TRUE),
    ('CABBAGE_PARATHA', 'Cabbage Paratha', NULL, 'MAIN', 'ROTI', 60.00, TRUE),
    ('PANEER_PARATHA', 'Paneer Paratha', NULL, 'MAIN', 'ROTI', 75.00, TRUE),
    ('METHI_THEPLA', 'Methi Thepla', NULL, 'MAIN', 'ROTI', 35.00, TRUE),
    ('BEETROOT_THEPLA', 'Beetroot Thepla', NULL, 'MAIN', 'ROTI', 35.00, TRUE),
    ('CHAPATI', 'Chapati', NULL, 'MAIN', 'ROTI', 15.00, TRUE),
    ('EGG_BHURJI_CHAPATI', '2 Egg Bhurji + Chapati', NULL, 'MAIN', 'COMBO', 80.00, TRUE),
    ('BOILED_EGG', 'Boiled Egg', NULL, 'MAIN', 'BREAKFAST', 15.00, TRUE),
    ('POHA', 'Poha', NULL, 'MAIN', 'BREAKFAST', 40.00, TRUE),
    ('UPMA', 'Upma', NULL, 'MAIN', 'BREAKFAST', 40.00, TRUE),
    ('SOYA_CHUNK', 'Soya Chunk', NULL, 'MAIN', 'MAIN_DISH', 50.00, TRUE),
    ('MATKI_SALAD', 'Matki Salad', NULL, 'MAIN', 'SNACK', 50.00, TRUE),
    ('SABUDANA_KHICHADI', 'Sabudana Khichadi', NULL, 'MAIN', 'BREAKFAST', 65.00, TRUE),
    ('FULL_PALAK_PANEER', 'Full Palak Paneer', NULL, 'MAIN', 'MAIN_DISH', 120.00, TRUE),
    ('HALF_PALAK_PANEER', 'Half Palak Paneer', NULL, 'MAIN', 'MAIN_DISH', 80.00, TRUE),
    ('HALF_PANEER_BHURJI', 'Half Paneer Bhurji', NULL, 'MAIN', 'MAIN_DISH', 90.00, TRUE),
    ('FULL_PANEER_BHURJI', 'Full Paneer Bhurji', NULL, 'MAIN', 'MAIN_DISH', 130.00, TRUE),
    ('FULL_CHICKEN_CURRY', 'Full Chicken Curry', NULL, 'MAIN', 'MAIN_DISH', 190.00, TRUE),
    ('HALF_CHICKEN_CURRY', 'Half Chicken Curry', NULL, 'MAIN', 'MAIN_DISH', 150.00, TRUE),
    ('TWO_EGG_FULL_CURRY', '2 Egg Full Curry', NULL, 'MAIN', 'MAIN_DISH', 120.00, TRUE),
    ('TWO_EGG_HALF_CURRY', '2 Egg Half Curry', NULL, 'MAIN', 'MAIN_DISH', 100.00, TRUE),
    ('CHEESE_SPECIAL_CHICKEN', 'Cheese Special Chicken', NULL, 'MAIN', 'MAIN_DISH', 225.00, TRUE),
    ('FULL_MASALA_BHAT', 'Full Masala Bhat', NULL, 'MAIN', 'RICE', 110.00, TRUE),
    ('HALF_MASALA_BHAT', 'Half Masala Bhat', NULL, 'MAIN', 'RICE', 80.00, TRUE),
    ('DAL_KHICHADI', 'Dal Khichadi', NULL, 'MAIN', 'MAIN_DISH', 80.00, TRUE),

    -- Separately confirmed add-ons
    ('EXTRA_CHAPATI', 'Extra Chapati', NULL, 'EXTRA', 'ROTI', 15.00, TRUE),
    ('EXTRA_RICE', 'Extra Rice', NULL, 'EXTRA', 'RICE', 30.00, TRUE),
    ('EXTRA_DAL', 'Extra Dal', NULL, 'EXTRA', 'DAL', 35.00, TRUE)
    ON CONFLICT (code) DO NOTHING;