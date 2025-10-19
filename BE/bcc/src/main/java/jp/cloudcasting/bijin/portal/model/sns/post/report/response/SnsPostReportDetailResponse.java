package jp.cloudcasting.bijin.portal.model.sns.post.report.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class SnsPostReportDetailResponse {
    private Long snsPostReportId;
    private Long snsPostInsightId;
    private String name;
    private Long jobId;
    private Long modelId;
    private Integer status;
    private String postUrl;
    private String imageReportName;
    private List<String> imageInsightList;
}
