ALTER TABLE ecg_history
ADD COLUMN patient_connection_id bigint references patient_connection(id);