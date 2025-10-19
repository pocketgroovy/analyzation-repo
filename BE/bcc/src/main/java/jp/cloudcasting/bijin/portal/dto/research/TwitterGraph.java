package jp.cloudcasting.bijin.portal.dto.research;

import java.util.List;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class TwitterGraph {

    private List<Integer> twitterFollowerDaily;
    private int twitterFollowerDailyRatio; // %表示
    private List<Double> twitterEngagementDaily;
    private int twitterEngagementDailyRatio; // %表示
    private double twitterEngagementDailyCurrent;
    private int dailyTwitterMax;
    private int dailyTwitterStep;

}
