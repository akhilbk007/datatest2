package com.alivecore.service.util.definition;

public class Utils {

    public static String encodeMessage(String message) {
        return (message.replaceAll(" ", "%20"));
    }



    private Utils() {

    }
}
