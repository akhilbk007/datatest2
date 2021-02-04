create table interpretation (
        id SERIAL primary key,
        history_id bigint references ecg_history (id) not null,
        timestamp bigint,
        remarks character varying(1000)
        );