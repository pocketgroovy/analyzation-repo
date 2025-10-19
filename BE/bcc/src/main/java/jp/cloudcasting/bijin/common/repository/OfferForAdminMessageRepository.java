package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferForAdminMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

/**
 * Offer for admin message repository
 */
public interface OfferForAdminMessageRepository extends JpaRepository<OfferForAdminMessage, Long>, JpaSpecificationExecutor<OfferForAdminMessage> {
    /*Get offer by id*/
    @Query(value="SELECT o.id, u.email AS email, u.name AS model_name, j.job_name, o.receiver_id as model_id, o.settlement_status FROM offer o INNER JOIN job j ON o.job_id = j.id INNER JOIN user u ON o.receiver_id = u.id WHERE o.id =:offerId", nativeQuery = true)
    OfferForAdminMessage getOfferForAdminMessage(Long offerId);
}
