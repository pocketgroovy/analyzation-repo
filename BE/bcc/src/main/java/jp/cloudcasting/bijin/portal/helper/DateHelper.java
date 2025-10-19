package jp.cloudcasting.bijin.portal.helper;

import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
public class DateHelper {

    public static final String KEY_OF_BEGIN = "begin";
    public static final String KEY_OF_END = "end";

    private static final String DEFAULT_OUTPUT_FORMAT = "yyyy/MM/dd HH:mm:ss";

    public static Map<String, String> makeBeginAndEndOfMonth(String toGetMonth, String inputFormat, String outputFormat) throws ParseException {

        // 指定フォーマットで文字列を受ける
        SimpleDateFormat inputSdf = new SimpleDateFormat(inputFormat);

        // date生成
        Date parsedDate = inputSdf.parse(toGetMonth);

        // 月初作成
        Calendar beginningOfTheMonth = Calendar.getInstance();
        beginningOfTheMonth.setTime(parsedDate);

        // 翌月の月初生成
        Calendar nextBeginningOfTheMonth = Calendar.getInstance();
        nextBeginningOfTheMonth.setTime(parsedDate);
        nextBeginningOfTheMonth.add(Calendar.MONTH, 1);

        if (Objects.isNull(outputFormat)) {
            outputFormat = DEFAULT_OUTPUT_FORMAT;
        }
        SimpleDateFormat outputSdf = new SimpleDateFormat(outputFormat);

        Map<String, String> period = new HashMap<String, String>() {
            {
                put(KEY_OF_BEGIN, outputSdf.format(beginningOfTheMonth.getTime()));
                put(KEY_OF_END, outputSdf.format(nextBeginningOfTheMonth.getTime()));
            }
        };

        return period;
    }

    /**
     * 起点となるDateから現在の年齢を計算
     *
     * @param date
     * @return
     */
    public static Integer makeAgeFromDate(Date date) {

        if (Objects.nonNull(date)) {
            Date now = new Date();
            Calendar nowCal = Calendar.getInstance();
            nowCal.setTime(now);
            nowCal.add(Calendar.DAY_OF_MONTH, 1);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            return (Integer.parseInt(sdf.format(nowCal.getTime())) - Integer.parseInt(sdf.format(date))) / 10000;
        } else {
            return null;
        }
    }

    /**
     * ターゲットDateの翌日のDateを取得
     *
     * @param date
     * @return
     */
    public static Date getNextDay(Date date){

        if(Objects.nonNull(date)){
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            Date result = calendar.getTime();
            return result;
        }else{
            return null;
        }
    }


    /**
     * Dateに指定の日を加算・減算した結果をDateで返す
     *
     * @param date
     * @param addDay
     * @return
     */
    public static Date addDay(Date date, int addDay) {

        if (Objects.nonNull(date)) {
            Calendar nowCal = Calendar.getInstance();
            nowCal.setTime(date);
            nowCal.add(Calendar.DAY_OF_MONTH, addDay);
            Date result = nowCal.getTime();
            return result;
        }else{
            return null;
        }

    }

    /**
     * Dateに指定の月を加算・減算した結果をDateで返す
     *
     * @param date
     * @param addMonth
     * @return
     */
    public static Date addMonth(Date date, int addMonth) {

        if (Objects.nonNull(date)){
            Calendar nowCal = Calendar.getInstance();
            nowCal.setTime(date);
            nowCal.add(Calendar.MONTH, addMonth);
            Date result = nowCal.getTime();
            return result;
        }else{
            return null;
        }

    }

    /**
     * Dateを指定のフォーマットの文字列に変換
     *
     * @param date
     * @param format
     * @return
     */
    public static String toFormatString(Date date, String format) {

        if (Objects.nonNull(date)){
            Calendar nowCal = Calendar.getInstance();
            nowCal.setTime(date);
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            String result = sdf.format(nowCal.getTime());
            return result;
        }else{
            return null;
        }

    }

    /**
     * 指定の月を減算・加算した結果を指定のフォーマットの文字列で取得
     *
     * @param date
     * @param addMonth
     * @param format
     * @return
     */
    public static String makeDateString(Date date, int addMonth, String format) {

        if (Objects.nonNull(date)){
            Date d = addMonth(date, addMonth);
            String result = toFormatString(d, format);
            return result;
        }else{
            return null;
        }

    }

}
