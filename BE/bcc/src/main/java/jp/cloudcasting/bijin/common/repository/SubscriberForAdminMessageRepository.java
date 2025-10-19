package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.common.entity.SubscriberForAdminMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

/**
 * Subscriber for admin message repository
 */
public interface SubscriberForAdminMessageRepository extends JpaRepository<SubscriberForAdminMessage, Long>, JpaSpecificationExecutor<SubscriberForAdminMessage> {
    /* Get subscriber by subscriber id */
    @Query(value="SELECT s.id, u.email, s.nickname, j.job_name, s.model_id FROM subscriber s INNER JOIN job j ON s.job_id = j.id INNER JOIN user u ON s.model_id = u.id WHERE s.id =:subscriberId", nativeQuery = true)
    SubscriberForAdminMessage getSubscriberForAdminMessage(Long subscriberId);
}
