package jp.cloudcasting.bijin.common.repository.sns.post.draft;

import jp.cloudcasting.bijin.portal.dto.sns.post.draft.DraftResponseDetailDto;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.SnsPostDraftSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftCsv;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftSearchResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SnsPostDraftCustomRepository {
    List<SnsPostDraftCsv> downloadSnsPostDraftCsv(String jobId);
    List<DraftResponseDetailDto> getDraftResponseDetailList(Long jobId, Long modelId);
    Page<SnsPostDraftSearchResponse> searchSnsPostDraft(SnsPostDraftSearchRequest request);
}
