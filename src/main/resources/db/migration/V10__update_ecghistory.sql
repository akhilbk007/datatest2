ALTER TABLE ecg_history
ADD COLUMN plan_id int references connection_plan (id);