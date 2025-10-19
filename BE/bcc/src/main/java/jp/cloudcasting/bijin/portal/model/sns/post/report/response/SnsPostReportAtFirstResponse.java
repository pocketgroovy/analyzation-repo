package jp.cloudcasting.bijin.portal.model.sns.post.report.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class SnsPostReportAtFirstResponse {
    private Long snsPostReportId;
    private Long jobId;
    private Long modelId;
    private String name;
    private Integer status;
}
