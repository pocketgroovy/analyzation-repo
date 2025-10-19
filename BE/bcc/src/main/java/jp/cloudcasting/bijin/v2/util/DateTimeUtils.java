package jp.cloudcasting.bijin.v2.util;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;

public class DateTimeUtils {

    private static final String[] dateFormats = {
            "yyyy-MM-dd",
            "yyyy-M-dd",
            "yyyy-MM-d",
            "yyyy-M-d"
    };

    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public static LocalDateTime toLocalDateTime(Timestamp date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static Date toDate(LocalDate localDate) {
        if (localDate == null) {
            return null;
        }
        return Date.from(localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
    }

    public static LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }

        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static LocalDate lastDayOfMonth(LocalDate date) {
        if (date == null) {
            return null;
        }

        return date.with(TemporalAdjusters.lastDayOfMonth());
    }

    public static LocalDate getLocalDate(String dateStr) {
        LocalDate date = null;
        for (String format : dateFormats) {
            try {
                date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(format));
            } catch (DateTimeParseException ignored) {}
        }
        return date;
    }

    public static String toLastDay(LocalDateTime localDateTime, int addMonth) {
        localDateTime = localDateTime.plusMonths(addMonth);
        int lastDay = LocalDate.of(localDateTime.getYear(), localDateTime.getMonth(), 1).lengthOfMonth();
        LocalDate nextLastDay = LocalDate.of(localDateTime.getYear(), localDateTime.getMonth(), lastDay);
        return nextLastDay.format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    }
}
