package jp.cloudcasting.bijin.common.enums;

public enum CancelType {
    ALL("全て", (byte) 1),
    NORMAL_PAYMENT("通常の決済", (byte) 2),
    CANCEL_PAYMENT("キャンセル", (byte) 3);

    private final String typeText;
    private final Byte typeNumber;

    CancelType(String typeText, Byte typeNumber) {
        this.typeText = typeText;
        this.typeNumber = typeNumber;
    }

    /**
     * Get type number
     *
     * @param typeText text style format
     * @return type number
     */
    public static Byte getTypeNumber(String typeText) {
        for (CancelType cancelType : values()) {
            if (cancelType.typeText.equals(typeText)) {
                return cancelType.typeNumber;
            }
        }
        return null;
    }

    public byte getTypeNumber() {
        return typeNumber;
    }
}
