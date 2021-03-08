package com.alivecor.service.util.definition;

import java.util.Calendar;

public class Utils {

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

    public static Calendar getCalendar()
    {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }

//    private Utils() {
//
//    }
}
