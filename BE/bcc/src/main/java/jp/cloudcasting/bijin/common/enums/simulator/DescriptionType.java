package jp.cloudcasting.bijin.common.enums.simulator;

public enum DescriptionType {
    OFFER_EVENT(1), OFFER_IMAGE(2), SNS(3);

    private final int numberDescriptionType;

    DescriptionType(int numberDescriptionType) {
        this.numberDescriptionType = numberDescriptionType;
    }

    public int getNumberDescriptionType() {
        return numberDescriptionType;
    }
}
