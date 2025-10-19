package jp.cloudcasting.bijin.portal.helper;

import jp.cloudcasting.bijin.portal.dto.research.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.stream.IntStream;


@Component
public class SnsGraphHelper {

    public static int STEP = 4;

    /**
     * 当月の日にちのリストを返す
     *
     * @return
     */
    public List<String> getDayLabel() {

        List<String> dayLabel = new ArrayList<>();

        Calendar calendar = GregorianCalendar.getInstance();
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, 0);
        int lastDayOfThisMonth = calendar.get(Calendar.DATE);
        IntStream.rangeClosed(1, lastDayOfThisMonth).forEach(d -> {
            dayLabel.add(d + "日");
        });

        return dayLabel;
    }

    /**
     * 週のリストを返す
     *
     * @return
     */
    public List<String> getWeeklyLabel() {

        List<String> weekLabel = new ArrayList<>();
        IntStream.rangeClosed(1, 5).forEach(w -> {
            weekLabel.add(w + "週");
        });

        return weekLabel;
    }

    /**
     * 月のリストを返す
     *
     * @return
     */
    public List<String> getMonthlyLabel() {

        List<String> monthLabel = new ArrayList<>();
        IntStream.rangeClosed(1, 12).forEach(m -> {
            monthLabel.add(m + "月");
        });

        return monthLabel;
    }

    private void calcScale(int max) {

        int step = 4;
        int unitBase = 4;
        int digit = max / step;
        int length = String.valueOf(digit).length();
        max = (int) Math.pow(10, length) * unitBase;
        step = max / step;
    }

}
