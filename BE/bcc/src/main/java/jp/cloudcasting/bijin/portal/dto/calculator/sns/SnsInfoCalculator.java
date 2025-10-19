package jp.cloudcasting.bijin.portal.dto.calculator.sns;

import lombok.Data;

@Data
public class SnsInfoCalculator {
    private Long twitterFollower;
    private Long instagramFollower;
    private Long youtubeFollower;
    private Long tiktokFollower;
    private Double youtubeAvgPlayCount;
    private Double twitterEngRate;
    private Double instagramEngRate;
    private Double tiktokEngRate;

    public SnsInfoCalculator() {
    }

    public SnsInfoCalculator(Long twitterFollower, Long instagramFollower, Long youtubeFollower, Double youtubeAvgPlayCount, Double twitterEngRate, Double instagramEngRate) {
        this.twitterFollower = twitterFollower;
        this.instagramFollower = instagramFollower;
        this.youtubeFollower = youtubeFollower;
        this.youtubeAvgPlayCount = youtubeAvgPlayCount;
        this.twitterEngRate = twitterEngRate;
        this.instagramEngRate = instagramEngRate;
    }
}
