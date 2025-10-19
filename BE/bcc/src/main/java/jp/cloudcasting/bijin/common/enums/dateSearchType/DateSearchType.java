package jp.cloudcasting.bijin.common.enums.dateSearchType;

public enum DateSearchType {
    BY_TRANSACTION_DATETIME((byte) 1),
    BY_WORK_DATETIME((byte) 2);

    private final byte typeNumber;

    DateSearchType(byte typeNumber) {
        this.typeNumber = typeNumber;
    }

    public byte getTypeNumber() {
        return typeNumber;
    }
}
