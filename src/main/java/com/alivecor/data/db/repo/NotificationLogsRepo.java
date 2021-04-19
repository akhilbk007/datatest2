package com.alivecor.data.db.repo;

import com.alivecor.data.db.model.NotificationLogs;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationLogsRepo extends JpaRepositoryImplementation<NotificationLogs, Long> {


}