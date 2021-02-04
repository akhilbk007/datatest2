create table connection_plan (
        id SERIAL primary key,
        connection_code character varying(100) ,
        max_ecg integer,
        max_days integer,
        description character varying(500)
        );