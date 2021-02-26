ALTER TABLE patient_connection
RENAME is_active TO connection_status;

ALTER TABLE patient_connection
ADD COLUMN status integer;

ALTER TABLE patient_connection
ADD COLUMN ecg_from_plan integer;

ALTER TABLE patient_connection
ADD COLUMN start_date_timestamp TIMESTAMPTZ;

ALTER TABLE patient_connection
ADD COLUMN end_date_timestamp TIMESTAMPTZ;

