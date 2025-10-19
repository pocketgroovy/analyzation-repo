package jp.cloudcasting.bijin.portal.dto.calculator.sns;

import lombok.Data;

import java.util.Date;

@Data
public class SnsInfoModel {
    private Date birthdate;
    private String twitterName;
    private Long twitterFollower;
    private String instagramName;
    private Long instagramFollower;
    private String youtubeName;
    private Long youtubeFollower;
    private String tiktokName;
    private Long tiktokFollower;

    public SnsInfoModel() {
    }

    public SnsInfoModel(Date birthdate, String twitterName, Long twitterFollower, String instagramName, Long instagramFollower, String youtubeName, Long youtubeFollower) {
        this.birthdate = birthdate;
        this.twitterName = twitterName;
        this.twitterFollower = twitterFollower;
        this.instagramName = instagramName;
        this.instagramFollower = instagramFollower;
        this.youtubeName = youtubeName;
        this.youtubeFollower = youtubeFollower;
    }
}
