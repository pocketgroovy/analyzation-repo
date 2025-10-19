package jp.cloudcasting.bijin.common.repository.sns.post.report;

import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportSearchResponse;
import org.springframework.data.domain.Page;

import java.util.List;

import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportCsv;

public interface SnsPostReportCustomRepository {

    Page<SnsPostReportSearchResponse> searchSnsPostReport(SnsPostSearchRequest request);

    List<SnsPostReportCsv> downloadSnsPostReportCsvByJobId(String jobId);
}
