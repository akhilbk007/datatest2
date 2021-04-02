create table if not exists topup_plan (
        id SERIAL primary key,
        name character varying(500) ,
        max_ecg integer not null,
        validity integer not null,
        is_active boolean
        );