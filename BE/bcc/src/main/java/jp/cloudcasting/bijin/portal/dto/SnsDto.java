package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Sns;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class SnsDto {
    private long userId;
    private long version;
    private String twitterAccessToken;
    private String facebookAccessToken;
    private String instagramAccessToken;
    private String blogUrl;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;

    public SnsDto (Sns sns) {
        this(
                sns.getModelId(),
                sns.getVersion(),
                sns.getTwitterAccessToken(),
                sns.getFacebookAccessToken(),
                sns.getInstagramAccessToken(),
                null,
                sns.getYoutubeChannelUrl(),
                sns.getYoutubeChannelRegisteredCount(),
                sns.getTiktokUserId(),
                sns.getTiktokFollowerCount()
        );
    }

    public SnsDto (Sns sns, boolean publicCheck) {
        this(
                sns.getModelId(),
                sns.getVersion(),
                sns.getTwitterAccessToken() != null ? "認証済み" : null,
                sns.getFacebookAccessToken() != null ? "認証済み" : null,
                sns.getInstagramAccessToken() != null ? "認証済み" : null,
                null,
                sns.getYoutubeChannelUrl(),
                sns.getYoutubeChannelRegisteredCount(),
                sns.getTiktokUserId(),
                sns.getTiktokFollowerCount()
        );
    }

    public SnsDto (Model model) {
        this(
                model.getUserId(),
                model.getSns() != null ? model.getSns().getVersion() : 0,
                model.getSns() != null ? model.getSns().getTwitterAccessToken() : null,
                model.getSns() != null ? model.getSns().getFacebookAccessToken() : null,
                model.getSns() != null ? model.getSns().getInstagramAccessToken() : null,
                model.getBlogUrl(),
                model.getSns() != null ? model.getSns().getYoutubeChannelUrl() : null,
                model.getSns() != null ? model.getSns().getYoutubeChannelRegisteredCount() : null,
                model.getSns() != null ? model.getSns().getTiktokUserId() : null,
                model.getSns() != null ? model.getSns().getTiktokFollowerCount() : null
        );
    }
}
