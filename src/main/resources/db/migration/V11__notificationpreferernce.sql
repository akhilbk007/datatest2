create table notification_preference (
        id SERIAL primary key,
        patient_id character varying(100) ,
       sms_is boolean,
	   email_is boolean
        );
