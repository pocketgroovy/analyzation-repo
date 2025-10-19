package jp.cloudcasting.bijin.portal.model.calculator.formula.calculate.money;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class OfferWithYoutube implements IMethodOfCalculating {
    private final int UNIT_PRICE_OF_FOLLOWER_BELOW = 15;
    private final int UNIT_PRICE_OF_FOLLOWER_ABOVE = 20;
    private double youtubeViewAvg;
    private long followerSns;
    private double followerRankFactor;
    private double snsOperation;
    private double secondaryUseSns;
    private double numberOfPostsOnSns;

    @Override
    public Double calculateRemunerationBelow() {
        Double salary =
                (this.youtubeViewAvg * getYoutubeFactor(this.followerSns) * this.UNIT_PRICE_OF_FOLLOWER_BELOW * this.followerRankFactor * this.snsOperation * this.numberOfPostsOnSns) +
                        (this.youtubeViewAvg * getYoutubeFactor(this.followerSns) * this.UNIT_PRICE_OF_FOLLOWER_BELOW * this.followerRankFactor * this.secondaryUseSns);
        return salary;
    }

    @Override
    public Double calculateRemunerationAbove() {
        Double salary =
                (this.youtubeViewAvg * getYoutubeFactor(this.followerSns) * this.UNIT_PRICE_OF_FOLLOWER_ABOVE * this.followerRankFactor * this.snsOperation * this.numberOfPostsOnSns) +
                        (this.youtubeViewAvg * getYoutubeFactor(this.followerSns) * this.UNIT_PRICE_OF_FOLLOWER_ABOVE * this.followerRankFactor * this.secondaryUseSns);
        return salary;
    }

    private Double getYoutubeFactor(long follower) {
        double[] factors = {1.2, 1.18, 1.16, 1.14, 1.12, 1.1, 1.08, 1.06, 1.04, 1.02, 1.0, 0.98, 0.96, 0.94, 0.92, 0.9, 0.88, 0.86, 0.84, 0.82, 0.8,
                0.78, 0.76, 0.74, 0.72, 0.7, 0.68, 0.66, 0.64, 0.62, 0.6};
        long[] followerMilestone = {0, 100000, 200000, 300000, 400000, 500000, 600000, 700000, 800000, 900000,
                1000000, 1100000, 1200000, 1300000, 1400000, 1500000, 1600000, 1700000, 1800000, 1900000, 2000000,
                2100000, 2200000, 2300000, 2400000, 2500000, 2600000, 2700000, 2800000, 2900000, 3000000};
        int index = 0;

        if (follower >= 3000000) {
            return 0.6;
        }
        while (index < followerMilestone.length - 1 && follower >= followerMilestone[index + 1]) {
            index++;
        }
        return factors[index];
    }
}
