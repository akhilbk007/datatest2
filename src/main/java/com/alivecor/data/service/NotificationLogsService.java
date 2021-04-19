package com.alivecor.data.service;

import com.alivecor.data.db.model.NotificationLogs;
import com.alivecor.data.db.repo.NotificationLogsRepo;
import com.alivecor.data.dto.response.NotificationLogsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationLogsService {
    @Autowired
    private NotificationLogsRepo notificationLogsRepo;

    public List<NotificationLogsDto> getAllnotificationLogs(Integer pageNo, Integer pageSize, String sortBy) {
        List<NotificationLogsDto> notificationLogsDtoList = new ArrayList<>();
        Pageable paging = PageRequest.of(pageNo, pageSize, Sort.by(sortBy).descending());
        Page<NotificationLogs> pagedResult = notificationLogsRepo.findAll(paging);
        for(NotificationLogs notificationLogs: pagedResult)
        {
            NotificationLogsDto notificationLogsDto = new NotificationLogsDto();
            notificationLogsDto.setPatientProfileId(notificationLogs.getPatientProfile().getId());
            notificationLogsDto.setRecordingId(notificationLogs.getRecordingId());
            notificationLogsDto.setNotification(notificationLogs.getNotification());
            notificationLogsDto.setStatus(notificationLogs.getStatus());
            notificationLogsDtoList.add(notificationLogsDto);

        }
      /*  if (pagedResult.hasContent()) {
            return pagedResult.getContent();
        } else {
            return new ArrayList<NotificationLogs>();
        }*/
        return notificationLogsDtoList;
    }
}
