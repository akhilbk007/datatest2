ALTER TABLE connection_plan ALTER COLUMN connection_code SET NOT NULL;
ALTER TABLE connection_plan ALTER COLUMN max_ecg SET NOT NULL;
ALTER TABLE connection_plan ALTER COLUMN duration SET NOT NULL;

ALTER TABLE patient_connection ALTER COLUMN patient_id SET NOT NULL;
ALTER TABLE patient_connection ALTER COLUMN plan_id SET NOT NULL;
ALTER TABLE patient_connection ALTER COLUMN ecg_consumed SET NOT NULL;
ALTER TABLE patient_connection ALTER COLUMN ecg_left SET NOT NULL;

ALTER TABLE patient_topup_history ALTER COLUMN patient_connection_id SET NOT NULL;
ALTER TABLE patient_topup_history ALTER COLUMN ecg_topup SET NOT NULL;
ALTER TABLE patient_topup_history ALTER COLUMN operator_id SET NOT NULL;


