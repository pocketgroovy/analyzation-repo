package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SubscriberForMultipleMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;


public interface SubscriberForMultipleMessageRepository extends JpaRepository<SubscriberForMultipleMessage, Long>, JpaSpecificationExecutor<SubscriberForMultipleMessage>{

	//　対象案件のステータスが「合格」「検討中」の応募者一覧の取得
	@Query("SELECT s FROM SubscriberForMultipleMessage s JOIN FETCH s.job LEFT JOIN FETCH s.sns WHERE s.job.id = :jobId AND ( s.subscriberStatus = 2 OR s.subscriberStatus = 3 ) ")
	List<SubscriberForMultipleMessage> findSubscriberByJobId(@Param("jobId") long jobId);
	
	@Query("SELECT s FROM SubscriberForMultipleMessage s JOIN FETCH s.job LEFT JOIN FETCH s.sns WHERE s.job.id = :jobId AND s.job.clientId = :clientId AND s.id IN (:subscribers)")
	List<SubscriberForMultipleMessage> findSubscriberBatchToMessage(@Param("jobId") long jobId, @Param("subscribers") List<Long> subscribers, @Param("clientId") long clientId);
	
	@Query("SELECT s FROM SubscriberForMultipleMessage s JOIN FETCH s.job LEFT JOIN FETCH s.sns WHERE s.job.id = :jobId AND s.id IN (:subscribers)")
	List<SubscriberForMultipleMessage> findSubscriberBatchToAdminMessage(@Param("jobId") long jobId, @Param("subscribers") List<Long> subscribers);
	
	@Query("SELECT s FROM SubscriberForMultipleMessage s JOIN FETCH s.job LEFT JOIN FETCH s.sns WHERE s.subscriberStatus = 0 AND s.job.id = :jobId AND s.job.clientId = :clientId")
	List<SubscriberForMultipleMessage> findSubscriberBatch(@Param("jobId") long jobId, @Param("clientId") long clientId);

	@Query("SELECT s FROM SubscriberForMultipleMessage s JOIN FETCH s.job LEFT JOIN FETCH s.sns WHERE (s.subscriberStatus = 0 OR s.subscriberStatus = 3) AND s.job.id = :jobId AND s.job.clientId = :clientId")
	List<SubscriberForMultipleMessage> findSubscriberSelectBatch(@Param("jobId") long jobId, @Param("clientId") long clientId);

	SubscriberForMultipleMessage findSubscriberForMultipleMessageById(long subscriberId);

	List<SubscriberForMultipleMessage> findSubscriberForMultipleMessagesByIdIn(List<Long> subscriberIds);

}