CREATE SCHEMA IF NOT EXISTS restaurant_app;
-- Permanently remove legacy waitlist records with the retired feature.
DROP TABLE IF EXISTS restaurant_app.waitlist_entries;
