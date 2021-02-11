create table ecg_history (
        id SERIAL primary key,
        patient_id character varying(100) not null,
        timestamp bigint,
        device_serial character varying(100) not null
        );