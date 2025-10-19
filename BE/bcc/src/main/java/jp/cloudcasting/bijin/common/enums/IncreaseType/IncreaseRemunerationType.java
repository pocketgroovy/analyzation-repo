package jp.cloudcasting.bijin.common.enums.IncreaseType;

import java.util.Objects;

public enum IncreaseRemunerationType {
    INCREASE_FEE((byte) 1, "報酬の増額", "（税抜）"),
    ACTUAL_COST((byte) 2, "実費増額", "（税込）");

    private final byte typeNumber;
    private final String typeText;
    private final String textBehind;

    IncreaseRemunerationType(byte typeNumber, String typeText, String textBehind) {
        this.typeNumber = typeNumber;
        this.typeText = typeText;
        this.textBehind = textBehind;
    }

    /**
     * Get type text
     *
     * @param typeNumber increase type
     * @return value of type number
     */
    public static String getTypeText(Byte typeNumber) {
        if (Objects.isNull(typeNumber) || typeNumber == 0) {
            return INCREASE_FEE.getTypeText();
        }
        for (IncreaseRemunerationType type : values()) {
            if (type.typeNumber == typeNumber) {
                return type.typeText;
            }
        }
        return "";
    }

    /**
     * Get text behind
     *
     * @param typeNumber increase type
     * @return value of type number
     */
    public static String getTextBehind(Byte typeNumber) {
        if (Objects.isNull(typeNumber) || typeNumber == 0) {
            return "";
        }
        for (IncreaseRemunerationType type : values()) {
            if (type.typeNumber == typeNumber) {
                return type.textBehind;
            }
        }
        return "";
    }

    public byte getTypeNumber() {
        return typeNumber;
    }

    public String getTypeText() {
        return typeText;
    }

    public String getTextBehind() {
        return textBehind;
    }
}
