\c mosip_resident

-- Restoring ip_address and host columns
ALTER TABLE resident.resident_session ADD COLUMN IF NOT EXISTS ip_address character varying(128);
ALTER TABLE resident.resident_session ADD COLUMN IF NOT EXISTS host character varying(128);
COMMENT ON COLUMN resident.resident_session.ip_address IS 'The ip_address of device from which the user logged in';
COMMENT ON COLUMN resident.resident_session.host IS 'The host of the site';

\echo 'resident.otp_transaction is not restored from resident.otp_transaction_archived: otp_hash and ref_id format changed in 1.3.3.'
\echo 'OTPs issued on either version cannot be validated on the other; residents request a new OTP.'
