ALTER TABLE connection_plan
RENAME  max_days TO duration;

ALTER TABLE connection_plan
RENAME description TO name;

ALTER TABLE connection_plan
ADD COLUMN is_active Boolean;

