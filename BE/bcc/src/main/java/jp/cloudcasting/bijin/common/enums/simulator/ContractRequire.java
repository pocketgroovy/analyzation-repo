package jp.cloudcasting.bijin.common.enums.simulator;

import jp.cloudcasting.bijin.common.enums.castRank.CastRank;

public enum ContractRequire {
    NOT_USE_CONTRACT_REQUIRE(0, "なし"),
    USE_CONTRACT_REQUIRE(1, "あり");

    private final int statusNumber;
    private final String statusText;

    ContractRequire(int statusNumber, String statusText) {
        this.statusNumber = statusNumber;
        this.statusText = statusText;
    }
    public static int getRankNumber(String statusText) {
        for (ContractRequire contractRequire : values()) {
            if (contractRequire.statusText.equals(statusText)) {
                return contractRequire.statusNumber;
            }
        }
        return 1;
    }


}