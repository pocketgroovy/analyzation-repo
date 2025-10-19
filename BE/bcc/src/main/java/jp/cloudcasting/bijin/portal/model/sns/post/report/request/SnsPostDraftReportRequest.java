package jp.cloudcasting.bijin.portal.model.sns.post.report.request;

import lombok.Data;

@Data
public class SnsPostDraftReportRequest {
    String offerId;
    String offerName;
    String clientName;
    String profileCode;
    String castName;
    Integer status;
    Integer page;
    Integer pageSize;
}
