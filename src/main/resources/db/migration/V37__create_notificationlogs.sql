create table if not exists notification_logs(
        id SERIAL primary key,
        patient_profile_id bigint references patient_profile(id) not null,
        ecg_recording_id character varying(100),
        status character varying(100),
        notification character varying(20)
        );