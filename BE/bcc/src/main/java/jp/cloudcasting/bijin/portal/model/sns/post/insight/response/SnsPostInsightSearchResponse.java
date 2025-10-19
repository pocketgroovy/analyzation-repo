package jp.cloudcasting.bijin.portal.model.sns.post.insight.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SnsPostInsightSearchResponse {
    private Long offerId;
    private String offerName;
    private String clientName;
    private String castName;
    private Byte jobType;
    private String clientId;
    private String profileCode;
    private Long reportId;
    private String submittedAt;
    private String image;
    private String img1;
    private String img2;
    private String img3;
    private String img4;
    private String img5;
    private Long insightId;
    private String postUrl;
    private Byte userType;
}
