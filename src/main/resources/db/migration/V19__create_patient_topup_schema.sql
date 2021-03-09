CREATE TABLE patient_topup (
        id SERIAL primary key,
        patient_connection_id bigint references patient_connection(id),
        ecg_topup integer,
        topup_timestamp TIMESTAMPTZ
);