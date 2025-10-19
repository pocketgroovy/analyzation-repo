package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SubscriberForAdminMessageBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Subscriber list for admin message repository
 */
public interface SubscriberListForAdminMessageRepository extends JpaRepository<SubscriberForAdminMessageBatch, Long>, JpaSpecificationExecutor<SubscriberForAdminMessageBatch> {
    /* Get list subscriber by job id and status */
    @Query(value="SELECT s.id, s.subscriber_status, s.model_id, s.profile_code FROM subscriber s WHERE s.job_id =:jobId AND s.subscriber_status =:status", nativeQuery = true)
    List<SubscriberForAdminMessageBatch> getListSubscriberForAdminMessage(Long jobId, byte status);
}
