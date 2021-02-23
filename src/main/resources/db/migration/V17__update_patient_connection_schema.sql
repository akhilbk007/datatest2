ALTER TABLE patient_connection
ADD COLUMN patient_profile_id bigint references patient_profile(id);