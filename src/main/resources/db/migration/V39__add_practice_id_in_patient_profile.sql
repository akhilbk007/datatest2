ALTER TABLE patient_profile
ADD COLUMN practice_id bigint references practice(id);