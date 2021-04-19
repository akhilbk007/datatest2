package com.alivecor.api.controller;


import com.alivecor.data.db.model.NotificationLogs;
import com.alivecor.data.dto.response.NotificationLogsDto;
import com.alivecor.data.service.NotificationLogsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NotificationLogsApi {

    Logger logger = LoggerFactory.getLogger(NotificationLogsApi.class);
    @Autowired
    NotificationLogsService notificationLogsService;

    @GetMapping("/notificationlogs")
    public List<NotificationLogsDto> getAllnotificationLogs(@RequestParam(defaultValue = "0") Integer pageNo,
                                                         @RequestParam(defaultValue = "100") Integer pageSize,
                                                         @RequestParam(defaultValue = "id") String sortBy) {

        List<NotificationLogsDto> notificationLogsList = notificationLogsService.getAllnotificationLogs(pageNo, pageSize, sortBy);
        return notificationLogsList;
    }

}
