-- V8__add_user_timezone.sql
-- Per-user IANA timezone (e.g. "America/Los_Angeles"), reported by the
-- browser after login. Used to compute "today" for journal entries created
-- without an explicit date (MCP / in-app agent), so a late-evening entry is
-- not filed under tomorrow just because the server runs on UTC.
-- Nullable: users who have not opened the web app since this shipped fall
-- back to the server's default zone (previous behavior).
ALTER TABLE `user` ADD COLUMN `timezone` VARCHAR(64) NULL;
