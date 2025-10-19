package jp.cloudcasting.bijin.common.enums.simulator;

public enum SnsUse {
    Twitter(1), INSTAGRAM(2), YOUTUBE(3), TIKTOK(4);
    private final int numberSnsUse;


    SnsUse(int numberSnsUse) {
        this.numberSnsUse = numberSnsUse;
    }

    public int getNumberSnsUse() {
        return numberSnsUse;
    }
}
