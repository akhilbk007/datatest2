package com.alivecor.utils;

import com.alivecor.data.db.model.User;
import com.alivecor.data.db.repo.UserRepository;
import com.alivecor.data.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;
import java.util.TimeZone;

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

    public static Date convertUtcToIst(Date utcDate) throws ParseException {

//        SimpleDateFormat utcFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        utcFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
//        String utcTime = utcFormatter.format(utcDate);
//        logger.info("utcTime: ---> {} ", utcTime);
//
//        Date utcTimeInstance = utcFormatter.parse(utcTime);
//        SimpleDateFormat indianFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        indianFormatter.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
//        String indianTime = indianFormatter.format(utcTimeInstance);
//        logger.info("indianTime: ---> {}", indianTime);
//
//        logger.info("IST Date object ---> {}", indianFormatter.parse(indianTime));
//        return indianFormatter.parse(indianTime);
        return utcDate;
    }
//    private Utils() {
//
//    }
}
