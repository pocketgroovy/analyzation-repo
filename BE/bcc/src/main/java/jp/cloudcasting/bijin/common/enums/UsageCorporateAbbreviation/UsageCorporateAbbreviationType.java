package jp.cloudcasting.bijin.common.enums.UsageCorporateAbbreviation;

public enum UsageCorporateAbbreviationType {
    NONE((byte) 0),
    NAME_AFTER((byte) 1),
    NAME_BEFORE((byte) 2);

    final byte typeNumber;

    UsageCorporateAbbreviationType(byte typeNumber) {
        this.typeNumber = typeNumber;
    }

    public byte getValue() {
        return typeNumber;
    }
}
