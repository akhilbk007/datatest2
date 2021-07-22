package com.alivecor.utils;

import com.alivecor.data.db.model.NotificationLogs;
import com.alivecor.data.db.model.PatientProfile;
import com.alivecor.data.db.model.User;
import com.alivecor.data.db.repo.NotificationLogsRepo;
import com.alivecor.data.db.repo.UserRepository;
import com.alivecor.data.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;
import java.util.stream.Collectors;

public class Utils {

    static Logger logger = LoggerFactory.getLogger(PatientService.class);

    public static Date getDayStartTime(Date dt, int days) {
        Date date;
        Calendar c = Calendar.getInstance();
        c.setTime(dt);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.add(Calendar.DATE, days);
        date = c.getTime();
        return date;
    }

    public static int getAge(Date dateOfBirth) {
        int age = 0;
        Calendar born = Calendar.getInstance();
        Calendar now = Calendar.getInstance();
        if (dateOfBirth != null) {
            now.setTime(new Date());
            born.setTime(dateOfBirth);
            if (born.after(now)) {
                throw new IllegalArgumentException("Can't be born in the future");
            }
            age = now.get(Calendar.YEAR) - born.get(Calendar.YEAR);
            if (now.get(Calendar.DAY_OF_YEAR) < born.get(Calendar.DAY_OF_YEAR)) {
                age -= 1;
            }
        }
        return age;
    }

    public static String readFile(String fileName) {
        String content = "";
        try {
            InputStream resource = new ClassPathResource(
                fileName).getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(resource));
            content = reader.lines()
                .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return content;
    }

    public void notificationLogs(PatientProfile patientProfile,
                                 String ecgRecording,
                                 String status,
                                 Notification notification, NotificationLogsRepo notificationLogsRepo) {
        NotificationLogs notificationLogs = new NotificationLogs();
        notificationLogs.setPatientProfile(patientProfile);
        notificationLogs.setRecordingId(ecgRecording);
        notificationLogs.setStatus(status);
        notificationLogs.setNotification(notification);
        notificationLogsRepo.save(notificationLogs);
    }

    /**
     * @return - returns details of the currently logged in user
     */
    public static User getUser(UserRepository userRepository) {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        logger.info("Details inside user object-->{} ", email);
        Optional<User> loggedInUser = userRepository.findByEmail(email);
        User user = new User();
        if (loggedInUser.isPresent()) {
            user = loggedInUser.get();
            logger.info("User details --{}", user);
        }
        return user;
    }
}
