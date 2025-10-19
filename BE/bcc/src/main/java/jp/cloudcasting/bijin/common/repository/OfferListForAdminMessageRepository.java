package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferForAdminMessageBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Offer for admin message repository
 */
public interface OfferListForAdminMessageRepository extends JpaRepository<OfferForAdminMessageBatch, Long>, JpaSpecificationExecutor<OfferForAdminMessageBatch> {
    /* Get list offer by job id and status */
    @Query(value="SELECT o.id, o.status, o.receiver_id as model_id, m.profile_code as profile_code " +
            " FROM offer o JOIN model m ON o.receiver_id = m.user_id" +
            " WHERE o.job_id =:jobId AND o.status =:status", nativeQuery = true)
    List<OfferForAdminMessageBatch> getListOfferForAdminMessage(Long jobId, byte status);
}
