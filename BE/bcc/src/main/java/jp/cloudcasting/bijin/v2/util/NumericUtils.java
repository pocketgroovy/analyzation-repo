package jp.cloudcasting.bijin.v2.util;

import java.math.RoundingMode;
import java.text.DecimalFormat;

public class NumericUtils {

    public static final String ROUND_PATTERN = "#";

    public static Double handleRoundNumber(double number, int decimalPart) {
        return (double) Math.round(number * decimalPart) / decimalPart;
    }

    public static boolean isDivisibleNumber(double amount, int decimalPart) {
        int decimalPartValue = (int) (amount * decimalPart % decimalPart);
        if (decimalPartValue == 0) {
            return true;
        } else {
            return false;
        }
    }

    public static String formatFloatingPoint(double number, int decimalPart) {
        boolean isDivisible = isDivisibleNumber(number, decimalPart);
        return isDivisible ? String.valueOf((int) number) : String.valueOf(handleRoundNumber(number, decimalPart));
    }

    public static String formatRoundNumber(double number, String pattern) {
        DecimalFormat df = new DecimalFormat(pattern);
        df.setRoundingMode(RoundingMode.HALF_UP);
        return df.format(number);
    }
}
