\c mosip_resident

-- Dropping ip_address and host columns as per security review
ALTER TABLE resident.resident_session DROP COLUMN IF EXISTS ip_address;
ALTER TABLE resident.resident_session DROP COLUMN IF EXISTS host;

-- ------------------------------------------------------------------------------------------
-- 1.3.3 stores otp_hash and ref_id as SHA-512 (128 hex chars) via
-- OtpManagerServiceImpl.sha512DigestAsPlainText. Existing rows cannot be rehashed.
--
-- NOTE: Copy live rows to resident.otp_transaction_archived first, then delete from
-- resident.otp_transaction. The archive is an operator snapshot only; the application
-- does not read it. Do not drop resident.otp_transaction — contact update still uses it.
-- CREATE TABLE IF NOT EXISTS keeps an existing archive if this script is re-run.
-- This hop is one-way; there is no rollback of these rows.
-- An OTP issued just before deploy will not validate; the resident requests a new one.
-- ------------------------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS resident.otp_transaction_archived AS
    SELECT * FROM resident.otp_transaction;

COMMENT ON TABLE resident.otp_transaction_archived IS
    'Archive of resident.otp_transaction taken before 1.3.2 to 1.3.3 OTP hash change. Operator snapshot only; not used by the application.';

DELETE FROM resident.otp_transaction;
