
-- V10: Add configurable daily meal order cut-off times.

ALTER TABLE business_settings
    ADD COLUMN breakfast_cutoff_time TIME NOT NULL DEFAULT '09:00:00',
    ADD COLUMN lunch_cutoff_time TIME NOT NULL DEFAULT '10:30:00',
    ADD COLUMN dinner_cutoff_time TIME NOT NULL DEFAULT '18:30:00';
