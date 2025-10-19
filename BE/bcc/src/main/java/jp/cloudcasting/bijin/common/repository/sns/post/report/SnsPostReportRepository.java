package jp.cloudcasting.bijin.common.repository.sns.post.report;

import jp.cloudcasting.bijin.common.entity.SnsPostReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SnsPostReportRepository extends JpaRepository<SnsPostReport, Long>, SnsPostReportCustomRepository {

    List<SnsPostReport> findAllByJobIdAndModelId(Long jobId, Long modelId);

    List<SnsPostReport> findAllByJobIdAndModelIdAndStatusNot(Long jobId, Long modelId, int status);

    @Query(value = "", nativeQuery = true)
    String getClientEmailByJobId(@Param("jobId") Long snsPostReportId);

    Integer countSnsPostReportByStatusGreaterThan(Integer stt);
}
