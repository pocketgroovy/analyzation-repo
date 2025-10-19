package jp.cloudcasting.bijin.portal.model.sns.post.draft.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class SnsPostDraftAtFirstResponse {
    private Long snsPostDraftId;
    private Long jobId;
    private Long modelId;
    private String name;
    private Integer status;
    private boolean isView;
}
