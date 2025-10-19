package jp.cloudcasting.bijin.common.enums;

public enum SnsStatus {
    YES("あり", (byte) 1),
    NO("なし", (byte) 2),
    OPTIONAL("任意", (byte) 0);

    private final String typeText;
    private final Byte typeNumber;

    SnsStatus(String typeText, Byte typeNumber) {
        this.typeText = typeText;
        this.typeNumber = typeNumber;
    }

    /**
     * Get type text
     *
     * @param typeNumber number style format
     * @return type text
     */
    public static String getTypeText(Byte typeNumber) {
        for (SnsStatus s : SnsStatus.values()) {
            if (s.typeNumber == typeNumber) {
                return s.typeText;
            }
        }
        return "";
    }

}
