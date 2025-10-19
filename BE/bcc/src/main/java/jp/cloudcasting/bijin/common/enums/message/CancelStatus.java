package jp.cloudcasting.bijin.common.enums.message;

public enum CancelStatus {
    CANCEL_DESIGNATION((byte) 5),
    CANCEL_NOMINATION((byte) 11);

    private final Byte typeNumber;

    CancelStatus(Byte typeNumber) {
        this.typeNumber = typeNumber;
    }

    public byte getTypeNumber() {
        return typeNumber;
    }
}
