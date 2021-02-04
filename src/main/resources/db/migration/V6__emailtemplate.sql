create table email_template (
        id SERIAL primary key,
        code character varying(50),
        template character varying(2000),
        is_active boolean
        );