CREATE TABLE patient_profile (
        id SERIAL primary key,
        patient_id character varying(100) not null,
        mrn character varying(100) not null,
        dob character varying(100),
        email character varying(100) not null,
        phone character varying(100),
        first_name character varying(100),
        last_name character varying(100),
        sex integer,
        is_sms boolean,
        is_email boolean,
        UNIQUE(mrn));