ALTER TABLE patient_topup
ADD COLUMN operator_id bigint references users(id);