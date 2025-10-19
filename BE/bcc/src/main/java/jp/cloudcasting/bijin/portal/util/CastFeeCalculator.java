package jp.cloudcasting.bijin.portal.util;

import jp.cloudcasting.bijin.portal.Constants;

public class CastFeeCalculator {

    public static int calcFeeCCI(int fee, int ratio, boolean inProduction, boolean hasTaxCode , boolean isStartCCI) {
        boolean hasTaxCodeCCI = isStartCCI ? hasTaxCode : true;
        double taxMultiplier = hasTaxCodeCCI ? (1 + Constants.Common.TAX / 100.0) : 1;
        double ratioMultiplier = inProduction ? (ratio / 100.0) : 1;
        return (int) Math.floor(fee * taxMultiplier * ratioMultiplier);
    }
}
