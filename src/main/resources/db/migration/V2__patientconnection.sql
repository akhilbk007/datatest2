create table patient_connection (
        id SERIAL primary key,
        patient_id character varying(100),
        start_date bigint,
        ecg_consumed integer,
        ecg_left integer,
        plan_id bigint references connection_plan (id),
        is_active boolean
        );