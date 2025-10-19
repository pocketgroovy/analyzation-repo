package jp.cloudcasting.bijin.v2.util;

import jp.cloudcasting.bijin.portal.Constants;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidationUtils {

    public static boolean isIntegerNumber(String input) {
        if (StringUtils.isBlank(input)) {
            return false;
        }

        Pattern pattern = Pattern.compile(Constants.Input.REGEXP_NUMERIC);
        Matcher matcher = pattern.matcher(input);
        return matcher.matches();
    }

    public static boolean validateDateWithPatterns(String inputDate) {
        boolean isPatternFailed1 = false;
        boolean isPatternFailed2 = false;
        boolean isPatternFailed3 = false;
        boolean isPatternFailed4 = false;
        try {
            LocalDate.parse(inputDate, DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        } catch (DateTimeParseException e) {
            isPatternFailed1 = true;
        }

        try {
            LocalDate.parse(inputDate, DateTimeFormatter.ofPattern("yyyy/MM/d"));
        } catch (DateTimeParseException e) {
            isPatternFailed2 = true;
        }

        try {
            LocalDate.parse(inputDate, DateTimeFormatter.ofPattern("yyyy/M/d"));
        } catch (DateTimeParseException e) {
            isPatternFailed3 = true;
        }

        try {
            LocalDate.parse(inputDate, DateTimeFormatter.ofPattern("yyyy/M/dd"));
        } catch (DateTimeParseException e) {
            isPatternFailed4 = true;
        }

        if (isPatternFailed1 && isPatternFailed2 && isPatternFailed3 && isPatternFailed4) {
            return true;
        } else {
            String convertPaymentDateFormat = inputDate.replaceAll("/", "-");
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            dateFormat.setLenient(false);

            try {
                dateFormat.parse(convertPaymentDateFormat);
                return false;
            } catch (ParseException e) {
                return true;
            }
        }
    }
}
