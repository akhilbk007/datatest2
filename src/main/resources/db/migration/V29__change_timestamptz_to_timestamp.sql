ALTER TABLE ecg_history
ALTER COLUMN creation_date TYPE TIMESTAMP;

ALTER TABLE patient_connection
ALTER COLUMN start_date_timestamp TYPE TIMESTAMP;

ALTER TABLE patient_connection
ALTER COLUMN end_date_timestamp TYPE TIMESTAMP;

ALTER TABLE patient_topup_history
ALTER COLUMN topup_timestamp TYPE TIMESTAMP;

ALTER TABLE patient_topup_history
ALTER COLUMN expire_timestamp TYPE TIMESTAMP;