package jp.cloudcasting.bijin.portal.util;

import jp.cloudcasting.bijin.portal.Constants;

public class TaxUtil {
    // 税込みの額を計算する
    public static int addTax(Integer amount, Double ratio, boolean inProduction) {
        if (amount == null || amount == 0) {
            return 0;
        }

        if (inProduction) {
            return (int)(amount * (1 + (Constants.Common.TAX / 100)) * ratio);
        } else {
            return (int)(amount * ratio);
        }
    }
}