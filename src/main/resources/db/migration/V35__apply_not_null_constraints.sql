ALTER TABLE patient_connection ALTER COLUMN start_date_timestamp SET NOT NULL;

ALTER TABLE ecg_history ALTER COLUMN creation_date SET NOT NULL;

ALTER TABLE interpretation ALTER COLUMN creation_date SET NOT NULL;

ALTER TABLE patient_topup_history ALTER COLUMN topup_timestamp SET NOT NULL;


