create table sms_template (
        id SERIAL primary key,
        code character varying(50),
        template character varying(500),
        is_active boolean
        );