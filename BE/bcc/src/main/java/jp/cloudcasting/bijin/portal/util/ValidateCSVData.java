package jp.cloudcasting.bijin.portal.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class ValidateCSVData {
    private final static String DATE_FORMAT = "yyyy/M/dd";

    public static boolean isDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty() || dateStr.trim().isEmpty()) {
            return true;
        }
        DateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        sdf.setLenient(false);
        try {
            sdf.parse(dateStr);
        } catch (ParseException e) {
            return false;
        }
        return true;
    }

    public static boolean isHalfWidthCharacters(String str) {
        if (str == null || str.isEmpty() || str.trim().isEmpty()) {
            return  true;
        }
        byte[] Char;
        for (int i = 0; i < str.length(); i++) {
            try {
                Char = (Character.toString(str.charAt(i))).getBytes("MS932");
            } catch (Exception e) {
                return false;
            }
            if (Char.length == 1) {
                return true;
            }
        }
        return false;
    }

    public static boolean isProfileCodeFormat(String str) {
        if (str == null || str.isEmpty() || str.trim().isEmpty()) {
            return  true;
        }

        try {
            return str.matches("[a-zA-Z0-9]+");
        } catch (Exception ex) {
            return false;
        }
    }

    public static boolean isNumber(String strNum) {
        if (strNum == null || strNum.isEmpty() || strNum.trim().isEmpty()) {
            return true;
        }
        try {
            double d = Double.parseDouble(strNum);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }
}
