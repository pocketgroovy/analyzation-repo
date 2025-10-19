package jp.cloudcasting.bijin.common.enums.castRank;

import java.util.Objects;

/**
 * Text and number rank for cast rank
 */
public enum CastRank {
    RANK_S("S", (byte) 4),
    RANK_A("A", (byte) 3),
    RANK_B("B", (byte) 2),
    RANK_C("C", (byte) 1);

    private final String rankText;
    private final Byte rankNumber;

    /**
     * Object constructor CastRank
     *
     * @param rankText rank text style
     * @param rankNumber rank number style
     */
    CastRank(String rankText, Byte rankNumber) {
        this.rankText = rankText;
        this.rankNumber = rankNumber;
    }

    /**
     * Get rank number
     *
     * @param rankText rank text style format
     * @return rank number
     */
    public static Byte getRankNumber(String rankText) {
        for (CastRank castRank : values()) {
            if (castRank.rankText.equals(rankText)) {
                return castRank.rankNumber;
            }
        }
        return null;
    }
}
