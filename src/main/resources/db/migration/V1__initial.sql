create table connection_plan (
        id SERIAL,
        connection_code character varying(100) primary key,
        max_ecg integer,
        max_days integer,
        description character varying(500)
        );