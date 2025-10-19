package jp.cloudcasting.bijin.common.repository.sns.post.insight;

import jp.cloudcasting.bijin.common.entity.SnsPostInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SnsPostInsightRepository extends JpaRepository<SnsPostInsight, Long>, SnsPostInsightCustomRepository {

    Optional<SnsPostInsight> findByReportId(Long reportId);

    boolean existsByReportId(Long reportId);

    Integer countAllByIdNotNull();
}
