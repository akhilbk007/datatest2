ALTER TABLE users
ADD COLUMN practice_id bigint references practice(id);