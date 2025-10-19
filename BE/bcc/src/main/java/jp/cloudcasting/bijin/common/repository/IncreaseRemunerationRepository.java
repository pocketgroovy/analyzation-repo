package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.portal.dto.IncreaseRemunerationListDto;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * service テーブルリポジトリ
 */
public interface IncreaseRemunerationRepository extends JpaRepository<IncreaseRemuneration, Long>, JpaSpecificationExecutor<IncreaseRemuneration> {
    
    /* 応募者IDからキャスト同意済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE subscriber_id = :subscriberId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1",nativeQuery = true)
    List<IncreaseRemuneration> findBySubscriberId(@Param("subscriberId") long subscriberId);

    /* 応募者IDからキャスト同意・決済済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE subscriber_id = :subscriberId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id IS NOT NULL",nativeQuery = true)
    List<IncreaseRemuneration> findCompletedAddFeeBySubscriberId(@Param("subscriberId") long subscriberId);

    /* 応募者IDとメッセージIDから決済済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE subscriber_id = :subscriberId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id IS NOT NULL AND message_id <> :messageId ",nativeQuery = true)
    List<IncreaseRemuneration> findCompletedAddFeeBySubscriberIdAndMessageId(@Param("subscriberId") long subscriberId,@Param("messageId") long messageId);

    /* 応募者IDと報酬増額IDから決済済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE subscriber_id = :subscriberId AND cast_acknowledgment_flag = 1  AND admin_approval_flag = 1 AND update_order_id IS NOT NULL AND id <> :id ",nativeQuery = true)
    List<IncreaseRemuneration> findCompletedAddFeeBySubscriberIdAndRemunerationId(@Param("subscriberId") long subscriberId,@Param("id") long remunerationId);

    /* 指名IDからキャスト同意済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE offer_id = :offerId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 ",nativeQuery = true)
    List<IncreaseRemuneration> findByOfferId(@Param("offerId") long offerId);

    /* 指名IDからキャスト同意済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE offer_id = :offerId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id IS NOT NULL",nativeQuery = true)
    List<IncreaseRemuneration> findCompletedAddFeeByOfferId(@Param("offerId") long offerId);

    /* 指名IDとメッセージIDから決済済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE offer_id = :offerId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id IS NOT NULL AND message_id <> :messageId ",nativeQuery = true)
    List<IncreaseRemuneration> findCompletedAddFeeByOfferIdAndMessageId(@Param("offerId") long offerId,@Param("messageId") long messageId);

    /* 指名IDと報酬増額IDから決済済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE offer_id = :offerId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id IS NOT NULL AND id <> :id ",nativeQuery = true)
    List<IncreaseRemuneration> findCompletedAddFeeByOfferIdAndRemunerationId(@Param("offerId") long offerId,@Param("id") long remunerationId);

    /* messageIDからキャスト同意済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE message_id = :messageId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1",nativeQuery = true)
    IncreaseRemuneration findByMessageId(@Param("messageId") long messageId);

    /* 応募者IDから追加決済の合計金額を取得 */
    @Query(value = "SELECT SUM(add_fee) FROM increase_remuneration WHERE cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND subscriber_id = :subscriberId AND message_id <> :messageId AND payment_timing = 1 AND complete_settlement_flag = 1 ",nativeQuery = true)
    Long calcAddFeeBySubscriberId(@Param("subscriberId") long subscriberId,@Param("messageId") long messageId);

    /* 指名IDから追加決済の合計金額を取得 */
    @Query(value = "SELECT SUM(add_fee) FROM increase_remuneration WHERE cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND admin_approval_flag = 1 AND offer_id = :offerId AND message_id <> :messageId AND payment_timing = 1 AND complete_settlement_flag = 1 ",nativeQuery = true)
    Long calcAddFeeByOfferId(@Param("offerId") long offerId,@Param("messageId") long messageId);

    /* 応募者IDから追加決済の合計金額を取得 */
    @Query(value = "SELECT SUM(add_fee) FROM increase_remuneration WHERE cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND subscriber_id = :subscriberId AND id <> :id AND payment_timing = 1 AND complete_settlement_flag = 1 ",nativeQuery = true)
    Long calcSubscriberAddFeeByRemunerationId(@Param("subscriberId") long subscriberId,@Param("id") long id);

    /* 指名IDから追加決済の合計金額を取得 */
    @Query(value = "SELECT SUM(add_fee) FROM increase_remuneration WHERE cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND offer_id = :offerId AND id <> :id AND payment_timing = 1 AND complete_settlement_flag = 1 ",nativeQuery = true)
    Long calcOfferAddFeeByRemunerationId(@Param("offerId") long offerId,@Param("id") long id);

    /* 決済IDからキャスト合意済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id = :orderId",nativeQuery = true)
    IncreaseRemuneration findByOrderId(@Param("orderId") long orderId);

    /* 決済ID,応募者IDからキャスト合意済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE subscriber_id = :subscriberId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id = :orderId",nativeQuery = true)
    IncreaseRemuneration findBySubscriberIdAndOrderId(@Param("subscriberId") long subscriberId,@Param("orderId") long orderId);

    /* 決済ID,指名IDからキャスト合意済みの追加決済を取得 */
    @Query(value = "SELECT * FROM increase_remuneration WHERE offer_id = :offerId AND cast_acknowledgment_flag = 1 AND admin_approval_flag = 1 AND update_order_id = :orderId",nativeQuery = true)
    IncreaseRemuneration findByOfferIdAndOrderId(@Param("offerId") long offerId,@Param("orderId") long orderId);

    /* 応募者IDから報酬増額のレコードをすべて取得 */
    @Query("SELECT i FROM IncreaseRemuneration i WHERE i.subscriber.id = :subscriberId")
    List<IncreaseRemuneration> findByListBySubscriberId(@Param("subscriberId") long subscriberId);

    /* 指名IDから報酬増額のレコードをすべて取得 */
    @Query("SELECT i FROM IncreaseRemuneration i WHERE i.offer.id = :offerId")
    List<IncreaseRemuneration> findByListByOfferId(@Param("offerId") long offerId);

    /* 決済IDからキャスト合意済みの追加決済を取得 */
    @Query(value = "SELECT i FROM IncreaseRemuneration i WHERE i.paymentTiming IN (:timing) ORDER BY CASE i.adminApprovalFlag WHEN 0 THEN 1 WHEN 1 THEN 2 ELSE 3 END,i.adminApprovalFlag,i.created DESC ")
    List<IncreaseRemuneration> findByList(@Param("timing")List<Byte> paymentTiming);

    @Query(value = "SELECT * FROM increase_remuneration i LEFT JOIN subscriber s ON s.id = i.subscriber_id LEFT JOIN offer o ON o.id = i.offer_id LEFT JOIN user su ON su.id = s.model_id LEFT JOIN user ou ON ou.id = o.receiver_id WHERE i.payment_timing IN (:timing) ORDER BY (CASE WHEN su.name IS NULL THEN ou.name ELSE su.name END) DESC",nativeQuery = true)
    List<IncreaseRemuneration> findByListOrderByCastNameDesc(@Param("timing")List<Byte> paymentTiming);

    @Query(value = "SELECT * FROM increase_remuneration i LEFT JOIN subscriber s ON s.id = i.subscriber_id LEFT JOIN offer o ON o.id = i.offer_id LEFT JOIN user su ON su.id = s.model_id LEFT JOIN user ou ON ou.id = o.receiver_id WHERE i.payment_timing IN (:timing) ORDER BY (CASE WHEN su.name IS NULL THEN ou.name ELSE su.name END) ASC",nativeQuery = true)
    List<IncreaseRemuneration> findByListOrderByCastNameAsc(@Param("timing")List<Byte> paymentTiming);

    @Query(value = "SELECT * FROM increase_remuneration i LEFT JOIN subscriber s ON s.id = i.subscriber_id LEFT JOIN offer o ON o.id = i.offer_id LEFT JOIN job sj ON sj.id = s.job_id LEFT JOIN job oj ON oj.id = o.job_id WHERE i.payment_timing IN (:timing) ORDER BY (CASE WHEN sj.job_name IS NULL THEN oj.job_name ELSE sj.job_name END) DESC",nativeQuery = true)
    List<IncreaseRemuneration> findByListOrderByJobNameDesc(@Param("timing")List<Byte> paymentTiming);

    @Query(value = "SELECT * FROM increase_remuneration i LEFT JOIN subscriber s ON s.id = i.subscriber_id LEFT JOIN offer o ON o.id = i.offer_id LEFT JOIN job sj ON sj.id = s.job_id LEFT JOIN job oj ON oj.id = o.job_id WHERE i.payment_timing IN (:timing) ORDER BY (CASE WHEN sj.job_name IS NULL THEN oj.job_name ELSE sj.job_name END) ASC",nativeQuery = true)
    List<IncreaseRemuneration> findByListOrderByJobNameAsc(@Param("timing")List<Byte> paymentTiming);

    @Query(value = "SELECT * FROM increase_remuneration i LEFT JOIN subscriber s ON s.id = i.subscriber_id LEFT JOIN offer o ON o.id = i.offer_id LEFT JOIN job sj ON sj.id = s.job_id LEFT JOIN job oj ON oj.id = o.job_id WHERE i.payment_timing IN (:timing) ORDER BY (CASE WHEN sj.id IS NULL THEN oj.id ELSE sj.id END) DESC",nativeQuery = true)
    List<IncreaseRemuneration> findByListOrderByJobIdDesc(@Param("timing")List<Byte> paymentTiming);

    @Query(value = "SELECT * FROM increase_remuneration i LEFT JOIN subscriber s ON s.id = i.subscriber_id LEFT JOIN offer o ON o.id = i.offer_id LEFT JOIN job sj ON sj.id = s.job_id LEFT JOIN job oj ON oj.id = o.job_id WHERE i.payment_timing IN (:timing) ORDER BY (CASE WHEN sj.id IS NULL THEN oj.id ELSE sj.id END) ASC",nativeQuery = true)
    List<IncreaseRemuneration> findByListOrderByJobIdAsc(@Param("timing")List<Byte> paymentTiming);

    @Query("SELECT i FROM IncreaseRemuneration i WHERE i.subscriber.job.id = :jobId AND i.paymentTiming = 0 AND i.castAcknowledgmentFlag = 1 AND i.adminApprovalFlag = 1")
    List<IncreaseRemuneration> updateCompletedFlgBySubscriber(@Param("jobId") long jobId);

    @Query("SELECT i FROM IncreaseRemuneration i WHERE i.offer.job.id = :jobId AND i.paymentTiming = 0 AND i.castAcknowledgmentFlag = 1 AND i.adminApprovalFlag = 1")
    List<IncreaseRemuneration> updateCompletedFlgByOffer(@Param("jobId") long jobId);

    @Query(value = "SELECT * FROM increase_remuneration i LEFT JOIN subscriber s ON s.id = i.subscriber_id LEFT JOIN offer o ON o.id = i.offer_id LEFT JOIN job sj ON sj.id = s.job_id LEFT JOIN job oj ON oj.id = o.job_id WHERE (CASE WHEN sj.id IS NULL THEN oj.id ELSE sj.id END) = :jobId ORDER BY i.id ASC",nativeQuery = true)
    List<IncreaseRemuneration> findByListByJobId(@Param("jobId") long jobId);
}