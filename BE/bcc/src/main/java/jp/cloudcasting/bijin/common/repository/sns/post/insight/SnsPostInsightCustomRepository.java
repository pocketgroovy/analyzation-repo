package jp.cloudcasting.bijin.common.repository.sns.post.insight;

import java.util.List;

import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.response.SnsPostInsightSearchResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.response.SnsPostInsightCsv;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

@Repository
public interface SnsPostInsightCustomRepository {

    Page<SnsPostInsightSearchResponse> searchSnsPostInsight(SnsPostSearchRequest request);

    List<SnsPostInsightCsv> downloadSnsPostInsightByJobId(String jobId);
}
