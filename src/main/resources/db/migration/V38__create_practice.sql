create table if not exists practice (
        id SERIAL primary key,
        name character varying(50),
        mrn_prefix character varying(10),
        emergency_number character varying(50),
        helpline_number character varying(50),
        api_key character varying(50),
        team_id character varying(50),
        bcc_emails character varying(500),
        is_bcc_enabled boolean,
        secondary_sms_phone character varying(500));