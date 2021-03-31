CREATE TABLE IF NOT EXISTS interpretation_schema (
       id SERIAL primary key,
       code character varying(20) not null,
       interpretation_value character varying(200),
       short_value character varying(100),
       interpretation_id bigint);