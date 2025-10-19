package jp.cloudcasting.bijin.common.enums.admin.cast;

/**
 * Text and number for cast exclusive info
 */
public enum BasicInfo {
    ALL("全て", (byte) 8),
    DATE_OF_BIRTH("生年月日", (byte) 0),
    GENDER("性別", (byte) 1),
    RESIDENT("在住", (byte) 2),
    ORIGIN_PREFECTURE("出身都道府県", (byte) 3),
    OCCUPATION("職業", (byte) 4),
    HEIGHT("身長", (byte) 5),
    SNS("SNS", (byte) 6),
    PRODUCTION_COMPANY("所属プロダクション", (byte) 7);

    private final String infoText;
    private final Byte infoNumber;

    /**
     * Object constructor ExclusiveInfo
     *
     * @param infoText info text style
     * @param infoNumber info number style
     */
    BasicInfo(String infoText, Byte infoNumber) {
        this.infoText = infoText;
        this.infoNumber = infoNumber;
    }

    /**
     * Get info number
     *
     * @param infoText info text style format
     * @return info number
     */
    public static Byte getInfoNumber(String infoText) {
        for (BasicInfo basicInfo : values()) {
            if (basicInfo.infoText.equals(infoText)) {
                return basicInfo.infoNumber;
            }
        }
        return null;
    }
}
