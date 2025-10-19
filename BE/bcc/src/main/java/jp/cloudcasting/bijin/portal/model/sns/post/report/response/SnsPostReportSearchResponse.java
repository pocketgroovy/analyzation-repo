package jp.cloudcasting.bijin.portal.model.sns.post.report.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SnsPostReportSearchResponse {
    private Long offerId;
    private String offerName;
    private String clientName;
    private String castName;
    private Byte jobType;
    private String clientId;
    private String profileCode;
    private Long id;
    private String submittedAt;
    private String postUrl;
    private String image;
    private Byte userType;
}
