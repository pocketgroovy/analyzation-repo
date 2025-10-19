package jp.cloudcasting.bijin.portal.dto.profile.sns;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CastSnsDto {
    //  Follower count
    private Integer instagramFollowerCount;
    private Integer youtubeFollowerCount;
    private Integer twitterFollowerCount;
    private Integer tiktokFollowerCount;

    //  Rate and view
    private Double instagramRate;
    private Double tiktokRate;
    private Double twitterRate;
    private Double youtubeAvgView;

    // Average comment
    private Double instagramAvgComment;
    private Double youtubeAvgComment;
    private Double twitterAvgComment;
    private Double tiktokAvgComment;

    //  Average like
    private Double instagramAvgLike;
    private Double youtubeAvgLike;
    private Double twitterAvgLike;
    private Double tiktokAvgLike;

    // Average follower Count before 1 month
    private Double avgInstagramFollowerCountBefore;
    private Double avgYoutubeFollowerCountBefore;
    private Double avgTwitterFollowerCountBefore;
    private Double avgTiktokFollowerCountBefore;

    //List 6 closet crawling users
    List<CrawlingUserDto> crawlingUserList;

    // Flag Check
    private Boolean isDisplaySns = false;

    private Boolean isRegistedInstagram = false;
    private Boolean isRegistedYoutube = false;
    private Boolean isRegistedTwitter = false;
    private Boolean isRegistedTiktok = false;
}
