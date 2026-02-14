package com.vlakiy.app.core.utils;

public class StringUtil {
    public static String getEmptyStringIfNull(String value) {
        if (value == null)
            return "";

        return value;
    }
}
