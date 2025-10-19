package jp.cloudcasting.bijin.common.enums.admin.cast;

/**
 * Text and number for basic info
 */
public enum ExclusiveInfo {
    ALL("全て", (byte) 5),
    MARITAL_STATUS("未婚・既婚", (byte) 0),
    CHILDREN("子供", (byte) 1),
    WEIGHT("体重", (byte) 2),
    MEASUREMENT("スリーサイズ", (byte) 3),
    SHOE_SIZE("靴のサイズ", (byte) 4);

    private final String infoText;
    private final Byte infoNumber;

    /**
     * Object constructor BasicInfo
     *
     * @param infoText rank text style
     * @param infoNumber rank number style
     */
    ExclusiveInfo(String infoText, Byte infoNumber) {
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
        for (ExclusiveInfo exclusiveInfo : values()) {
            if (exclusiveInfo.infoText.equals(infoText)) {
                return exclusiveInfo.infoNumber;
            }
        }
        return null;
    }
}
