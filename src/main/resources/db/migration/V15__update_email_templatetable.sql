ALTER TABLE email_template
ALTER COLUMN template TYPE character varying(10000);

ALTER TABLE email_template
DROP COLUMN template_id;