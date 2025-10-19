package jp.cloudcasting.bijin.common.enums.simulator;

public enum SecondaryPost {
    NOT_USE_SECONDARY_POST(0),
    USE_SECONDARY_POST(1);

    private final int statusNumber;

    SecondaryPost(int statusNumber) {
        this.statusNumber = statusNumber;
    }

    public int getStatusNumber() {
        return statusNumber;
    }
}
