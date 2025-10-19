package jp.cloudcasting.bijin.portal.util;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Created by k-kato on 2017/06/15.
 */
public class ConvertDateFormatUtil {
    public static String toDateFormat(Date date) {
        return date != null ? new SimpleDateFormat("yyyy/MM/dd HH:mm").format(date) : "";
    }

    public static String toDateFormatWithoutZero(Date date) {
        return date != null ? new SimpleDateFormat("yyyy/M/d").format(date) : "";
    }

    public static String toDateFormat(Timestamp date) {
        return date != null ? new SimpleDateFormat("yyyy/MM/dd HH:mm").format(date) : "";
    }

    public static String toDayFormat(Date date) {
        return date != null ? new SimpleDateFormat("yyyy/MM/dd").format(date) : "";
    }

    public static String toDayFormat(Timestamp date) {
        return date != null ? new SimpleDateFormat("yyyy/MM/dd").format(date) : "";
    }

    public static String toYearFormat(Timestamp date) {
        return date != null ? new SimpleDateFormat("yyyy").format(date) : "";
    }

    public static String toLastDay(Date date, int addMonth) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");

        LocalDateTime ldt = LocalDateTime.ofInstant(date.toInstant(), ZoneId.of("Asia/Tokyo")).plusMonths(addMonth);
        int lastDay = LocalDate.of(ldt.getYear(), ldt.getMonth(), 1).lengthOfMonth();
        LocalDate nextLastDay = LocalDate.of(ldt.getYear(), ldt.getMonth(), lastDay);

        return nextLastDay.format(dateTimeFormatter);
    }
}