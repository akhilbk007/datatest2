package com.alivecore.service.data.service;

import com.alivecore.service.data.db.dto.Sender;
import org.springframework.stereotype.Service;

@Service
public class SmsService {

    public void sendSMS() {
        try {
// Below example is for sending Plain text
            Sender s = new Sender("sms6.rmlconnect.net", 8080, "Medantatrans",
                "Medanta1", "test for unicode", "1", "0", "9654442162",
                "MEDNTA", "1601100000000000352", "1007024878557345351");
            s.submitMessage();
// Below example is for sending unicode
            Sender s1 = new Sender("sms6.rmlconnect.net", 8080, "Medantatrans",
                "Medanta1", "test for unicode", "1", "0", "7011338644",
                "MEDNTA", "1601100000000000352", "1007024878557345351");
            s1.submitMessage();
        } catch (
            Exception ex) {

        }
    }


    private static StringBuffer convertToUnicode(String regText) {
        char[] chars = regText.toCharArray();
        StringBuffer hexString = new StringBuffer();
        for (int i = 0; i < chars.length; i++) {
            String iniHexString = Integer.toHexString((int) chars[i]);
            if (iniHexString.length() == 1)
                iniHexString = "000" + iniHexString;
            else if (iniHexString.length() == 2)
                iniHexString = "00" + iniHexString;
            else if (iniHexString.length() == 3)
                iniHexString = "0" + iniHexString;
            hexString.append(iniHexString);
        }
        System.out.println(hexString);
        return hexString;
    }
}
