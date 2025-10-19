package jp.cloudcasting.bijin.portal.model.sns.post.draft.response;

import java.sql.Timestamp;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SnsPostDraftSearchResponse {
    private Long id;
    private Long offerId;
    private String offerName;
    private String clientName;
    private String castName;
    private String submittedAt;
    private String repliedAt;
    private Byte jobType;
    private String status;
    private String clientId;
    private String profileCode;
    private Byte userType;
    private Timestamp requestStartTime;
    private Timestamp requestEndTime;
}
