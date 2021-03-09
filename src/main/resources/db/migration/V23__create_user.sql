CREATE TABLE users (
    id SERIAL primary key,
    email character varying(100),
    password character varying(100),
    api_key character varying(100),
    role character varying(100),
    created_at bigint,
    mobile_no character varying(100),
    is_active boolean,
    UNIQUE(email)
);