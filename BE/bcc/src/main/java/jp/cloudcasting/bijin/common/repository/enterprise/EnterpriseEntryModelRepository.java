package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseEntryModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


/**
 * model テーブルリポジトリ
 */
public interface EnterpriseEntryModelRepository extends JpaRepository<EnterpriseEntryModel, Long>, JpaSpecificationExecutor<EnterpriseEntryModel> {

    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, s.subscriber_status FROM job j INNER JOIN subscriber s ON s.job_id = j.id INNER JOIN model m ON m.user_id = s.model_id AND m.agency_code = :agencyCode INNER JOIN user u ON u.id = m.user_id WHERE j.id = :jobId AND (NOT EXISTS (SELECT * FROM settlement_order so WHERE so.order_id = s.settlement_order_id) OR s.subscriber_status <> 2)  ORDER BY s.id ASC", nativeQuery = true)
    List<EnterpriseEntryModel> getAppliedAffiliationCastList(@Param("jobId") long jobId, @Param("agencyCode") String agencyCode);

    @Query(value = "SELECT m.user_id, u.name, m.profile_code, bms_image_hash1, s.subscriber_status FROM job j INNER JOIN subscriber s ON s.job_id = j.id INNER JOIN settlement_order so ON so.order_id = s.settlement_order_id INNER JOIN model m ON m.user_id = s.model_id AND m.agency_code = :agencyCode INNER JOIN user u ON u.id = m.user_id WHERE j.id = :jobId AND s.subscriber_status = 2 ORDER BY s.id ASC", nativeQuery = true)
    List<EnterpriseEntryModel> getConfirmedAffiliationCastList(@Param("jobId") long jobId, @Param("agencyCode") String agencyCode);

}