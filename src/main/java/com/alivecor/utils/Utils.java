package com.alivecor.utils;

import com.alivecor.data.db.model.User;
import com.alivecor.data.db.repo.UserRepository;
import com.alivecor.data.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;

public class Utils {

    static Logger logger = LoggerFactory.getLogger(PatientService.class);

    @Deprecated
    public static String encodeMessage(String message) {
        return (message.replaceAll(" ", "%20"));
    }

    public static String getTenDigitMobileNo(String mobileNo) {
        if (mobileNo.length() < 10) {
            return mobileNo;
        } else {
            return mobileNo.substring(mobileNo.length() - 10);
        }
    }

    public static Calendar getCalendar() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }


    public static long getISTTimeStamp(LocalDateTime localDateTime, long day, long hour, long minute, boolean isToPlus) {
        if (isToPlus) {
            localDateTime = localDateTime.plusDays(day).plusHours(hour).plusMinutes(minute);
        } else {
            localDateTime = localDateTime.minusDays(day).minusHours(hour).minusMinutes(minute);
        }
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.of("Asia/Kolkata"));
        return zonedDateTime.toInstant().toEpochMilli();

    }

    public static Date getDate(int plusDays) {

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar.add(Calendar.DATE, plusDays); //minus number would decrement the days
        return calendar.getTime();
    }

  public static Date addDays(Date d, int days) {
        Date d2 = new Date();
        d2.setTime(d.getTime() + days * 1000 * 60 * 60 * 24);
        return d2;
    }
//    private Utils() {
//
//    }
}
