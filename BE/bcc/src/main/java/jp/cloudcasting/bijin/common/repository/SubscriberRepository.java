package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.dto.CastInfoDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * subscriber テーブルリポジトリ
 */
public interface SubscriberRepository extends JpaRepository<Subscriber, Long>, JpaSpecificationExecutor<Subscriber>{
	
	@Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId")
	List<Subscriber> findByJobId(@Param("jobId") long jobId);

	@Query("SELECT COUNT(s) FROM Subscriber s WHERE s.job.id = :jobId")
	int countByJobId(@Param("jobId") long jobId);

//	@Query("SELECT s.email FROM Subscriber s WHERE s.job.id = :jobId")
//	List<String> findEmailByJobId(@Param("jobId") long jobId);
	
	/* クライアントIDが一致している応募者一覧 */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId ORDER BY s.id DESC")
	Page<Subscriber> findBySubscribersClient(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧昇順 */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId ORDER BY s.job.id ASC")
	Page<Subscriber> findBySubscribersClientSortAsc(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧降順 */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId ORDER BY s.job.id DESC")
	Page<Subscriber> findBySubscribersClientSortDesc(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧昇順(ニックネームでsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId ORDER BY s.nickname ASC")
	Page<Subscriber> findBySubscribersClientSortByModelAsc(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧降順(ニックネームでsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId ORDER BY s.nickname DESC")
	Page<Subscriber> findBySubscribersClientSortByModelDesc(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧昇順(応募日時でsort)*/
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId ORDER BY s.registerDatetime ASC")
	Page<Subscriber> findBySubscribersClientSortByRegisterAsc(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧降順(応募日時でsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId ORDER BY s.registerDatetime DESC")
	Page<Subscriber> findBySubscribersClientSortByRegisterDesc(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧(合否ステータスで) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND s.subscriberStatus = :subscriberStatus ORDER BY s.job.id DESC")
	Page<Subscriber> findBySubscribersClientByStatus(@Param("clientId") long clientId, @Param("subscriberStatus") byte subscriberStatus, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧(メッセージ有)*/
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) ORDER BY s.job.id DESC")
	Page<Subscriber> findBySubscribersClientWithMessages(@Param("clientId") long clientId, Pageable pageRequest);
	
	/* クライアントIDが一致しており、案件ごとにソートされた応募者一覧(メッセージ無) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND (s.subscriberStatus <= 1 OR s.subscriberStatus >= 4) ORDER BY s.job.id DESC")
	Page<Subscriber> findBySubscribersClientWithoutMessages(@Param("clientId") long clientId, Pageable pageRequest);	
	
	/* クライアントIDが一致しており、合格or検討中の状態の応募者一覧 */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND (s.subscriberStatus = :pass OR s.subscriberStatus = :substitute) ORDER BY s.id DESC")
	Page<Subscriber> findByMessagesClient(@Param("clientId") long clientId, @Param("pass")byte pass, @Param("substitute")byte substitute, Pageable pageRequest);
	
	/* クライアントIDが一致しており、合格or検討中の状態の応募者一覧(案件でsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND (s.subscriberStatus = :pass OR s.subscriberStatus = :substitute) ORDER BY s.job.id ASC")
	Page<Subscriber> findByMessagesClientJobSortAsc(@Param("clientId") long clientId, @Param("pass")byte pass, @Param("substitute")byte substitute, Pageable pageRequest);
	
	/* クライアントIDが一致しており、合格or検討中の状態の応募者一覧(案件でsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND (s.subscriberStatus = :pass OR s.subscriberStatus = :substitute) ORDER BY s.job.id DESC")
	Page<Subscriber> findByMessagesClientJobSortDesc(@Param("clientId") long clientId, @Param("pass")byte pass, @Param("substitute")byte substitute, Pageable pageRequest);
	
	/* クライアントIDが一致しており、合格or検討中の状態の応募者一覧(ニックネームでsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND (s.subscriberStatus = :pass OR s.subscriberStatus = :substitute) ORDER BY s.nickname ASC")
	Page<Subscriber> findByMessagesClientSortAsc(@Param("clientId") long clientId, @Param("pass")byte pass, @Param("substitute")byte substitute, Pageable pageRequest);
	
	/* クライアントIDが一致しており、合格or検討中の状態の応募者一覧(ニックネームでsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId AND (s.subscriberStatus = :pass OR s.subscriberStatus = :substitute) ORDER BY s.nickname DESC")
	Page<Subscriber> findByMessagesClientSortDesc(@Param("clientId") long clientId, @Param("pass")byte pass, @Param("substitute")byte substitute, Pageable pageRequest);
	
	/* モデル:メッセージ画面 */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) ORDER BY s.id DESC")
	Page<Subscriber> findByMessagesModel(@Param("profileCode") String profileCode, Pageable pageRequest);
	
	/* モデル:メッセージ画面 */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) ORDER BY s.id DESC")
	List<Subscriber> findByMessagesListModel(@Param("profileCode") String profileCode);
	
	/* cast:メッセージ画面 不合格も取得する(CC-139) */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3 OR s.subscriberStatus = 4) ORDER BY s.id DESC")
	List<Subscriber> findSubscriberMessagesByModel(@Param("profileCode") String profileCode);
	
	/* モデル:履歴画面 */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode ")
	List<Subscriber> findByAllMessagesModel(@Param("profileCode") String profileCode);
	
	/* モデル:履歴画面(決済済み案件) */
	@Query("SELECT s FROM Subscriber s WHERE s.subscriberStatus = 2 AND s.profileCode = :profileCode ")
	List<Subscriber> findByPaymentAllMessagesModel(@Param("profileCode") String profileCode);

	/* モデル:履歴画面(ステータス一致) */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND s.subscriberStatus = :status ")
	List<Subscriber> findByMatchMessagesModel(@Param("profileCode") String profileCode,@Param("status") byte status);
	
	/* モデル:履歴画面(応募中、検討中) */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 0 OR s.subscriberStatus = 3) ")
	List<Subscriber> findSubscribedListForModel(@Param("profileCode") String profileCode);
	
	/* モデル:履歴画面(辞退、不合格) */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 1 OR s.subscriberStatus = 4) ")
	List<Subscriber> findSubscriberListFailureForModel(@Param("profileCode") String profileCode);
	
	/* モデル:履歴画面(辞退、不合格) */
	@Query("SELECT s FROM Subscriber s WHERE s.id IN (:subscriberIds)")
	List<Subscriber> findSubscribersBySubscriberIds(@Param("subscriberIds") List<Long> subscriberIds);
	
	/* モデル:メッセージ画面(クライアントごとにsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) ORDER BY s.job.client.id DESC")
	Page<Subscriber> findByMessagesModelSort(@Param("profileCode") String profileCode, Pageable pageRequest);
	
	/* モデル:メッセージリスト(クライアントごとにsort) */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) ORDER BY s.job.client.id DESC")
	List<Subscriber> findByMessagesModel(@Param("profileCode") String profileCode);
	
	/* 案件IDが一致している応募者一覧 */
	@Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId ORDER BY s.id DESC")
	Page<Subscriber> findBySubscribersJob(@Param("jobId") long jobId, Pageable pageRequest);
	
	/* 案件IDが一致している応募者一覧 (判定ステータスでsort)*/
	@Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId ORDER BY s.subscriberStatus ASC")
	Page<Subscriber> findBySubscribersJobSort(@Param("jobId") long jobId, Pageable pageRequest);	
	
	/** クライアント 応募者一覧: 案件名検索 */	
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.id = :clientId  AND s.job.jobName LIKE %:jobName% ORDER BY s.id DESC")
	Page<Subscriber> subscriberForJobName(@Param("clientId") long clientId, @Param("jobName") String jobName,Pageable pageRequest);
	
	/* プロフィールコードと応募者ステータスが一致している応募者一覧 */
	@Query("SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND s.subscriberStatus = :subscriberStatus ORDER BY s.id DESC")
	Page<Subscriber> findByJobsApplied(@Param("profileCode") String profileCode, @Param("subscriberStatus") byte subscriberStatus,Pageable pageRequest);
	
	/* jobIDとprofileCodeが一致している応募者 */
	@Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId AND s.profileCode = :profileCode ORDER BY s.id DESC")
	Subscriber findBySameSubscribersCheck(@Param("jobId") long jobId, @Param("profileCode") String profileCode);

	@Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Subscriber s WHERE s.job.id = :jobId AND s.profileCode = :profileCode")
	boolean hasApplied(@Param("profileCode") String profileCode, @Param("jobId") long jobId);
	
	@Modifying(clearAutomatically = true)
	@Query("UPDATE Subscriber s SET s.subscriberStatus = 4 WHERE s.job.id = :jobId")
	@Transactional
	void failAllApplicants(@Param("jobId") long jobId);
	
	/* クライアントのメッセージ管理画面　応募者ステータス絞り込み */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.userId = :clientId AND s.subscriberStatus = :subscriberStatus ORDER BY s.id DESC")
	Page<Subscriber> findBySubscriberStatus(@Param("clientId") long clientId, @Param("subscriberStatus") byte subscriberStatus, Pageable pageRequest);
	
	/* クライアントのメッセージ管理画面　案件名絞り込み */
	@Query("SELECT s FROM Subscriber s WHERE s.job.client.userId = :clientId AND s.job.jobName LIKE %:jobName% AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) ORDER BY s.id DESC")
	Page<Subscriber> findByJobName(@Param("clientId") long clientId, @Param("jobName") String jobName, Pageable pageRequest);	
	
	/* Get all subsribers in specific job id and client */
	@Query("SELECT s FROM Subscriber s WHERE s.subscriberStatus = 0 AND s.job.id = :jobId AND s.job.client.id = :clientId")
	List<Subscriber> findSubscriberBatch(@Param("jobId") long jobId, @Param("clientId") long clientId);

	@Query("SELECT s FROM Subscriber s WHERE (s.subscriberStatus = 0 OR s.subscriberStatus = 3) AND s.job.id = :jobId AND s.job.client.id = :clientId")
	List<Subscriber> findSubscriberSelectBatch(@Param("jobId") long jobId, @Param("clientId") long clientId);

	@Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId AND s.job.client.id = :clientId AND s.id IN (:subscribers)")
	List<Subscriber> findSubscriberBatchToMessage(@Param("jobId") long jobId, @Param("subscribers") List<Long> subscribers, @Param("clientId") long clientId);

	/* Update status by batch */
	@Modifying(clearAutomatically = true)
	@Query("UPDATE Subscriber AS s SET s.subscriberStatus = :updateStatus, s.version = (s.version + 1) WHERE s.id = :subscriberId")
	@Transactional
	void changeStatusByBatch(@Param("subscriberId") long subscriberId, @Param("updateStatus") byte updateStatus);

	@Modifying(clearAutomatically = true)
	@Query("UPDATE Subscriber AS s SET s.subscriberStatus = :afterStatus, s.version = (s.version + 1) WHERE s.job.id = :jobId AND s.subscriberStatus = :beforeStatus")
	@Transactional
	void changeSubscriberStatusBatchByStatus(@Param("jobId") long jobId, @Param("beforeStatus") byte beforeStatus, @Param("afterStatus") byte afterStatus);

	/* プロフィールコードが一致しており、合格or検討中の状態の応募者一覧(最新更新日時でsort) */
	@Query("SELECT s FROM Subscriber s LEFT JOIN s.messages m WHERE s.job.client.userId = :clientId AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) AND s.messages IS NOT EMPTY GROUP BY s ORDER BY MAX(m.senderDatetime) ASC")	
	Page<Subscriber> findByMessagesClientSortUpdateTimeAsc(@Param("clientId") long clientId, Pageable pageRequest);	
	
	/* プロフィールコードが一致しており、合格or検討中の状態の応募者一覧(最新更新日時でsort) */
	@Query("SELECT s FROM Subscriber s LEFT JOIN s.messages m WHERE s.job.client.userId = :clientId AND (s.subscriberStatus = 2 OR s.subscriberStatus = 3) AND s.messages IS NOT EMPTY GROUP BY s ORDER BY MAX(m.senderDatetime) DESC")	
	Page<Subscriber> findByMessagesClientSortUpdateTimeDesc(@Param("clientId") long clientId, Pageable pageRequest);
	
	// get jobs that the model had applied
	@Query("SELECT COUNT(s) FROM Subscriber s WHERE s.profileCode = :profileCode AND (s.subscriberStatus = 0 OR s.subscriberStatus = 3)")
	int numAppliedJobs(@Param("profileCode") String profileCode);
	
	// get unread messages of model
	@Query("SELECT COUNT(s) FROM Subscriber s WHERE s.profileCode = :profileCode AND s.subscriberStatus IN (2,3) AND s.messages IS NOT EMPTY AND (SELECT COUNT(m) FROM s.messages m WHERE m.receiverId = s.id AND m.readFlg = 0) > 0")
	int numUnreadMessages(@Param("profileCode") String profileCode);
	
    @Query(value = "SELECT COUNT(*) FROM message m LEFT JOIN subscriber s ON s.id = m.subscriber_id WHERE s.subscriber_status IN (2,3) AND m.read_flg = 0 AND s.profile_code = :profileCode AND m.receiver_type >= 2",nativeQuery = true)
    int numUnreadSubscriberMessages(@Param("profileCode") String profileCode);
	
	// 案件IDのステータス情報を取得する
	@Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId AND s.subscriberStatus IN (:subscriberStatusList)")
	List<Subscriber> findByJobIdAndSubscriberStatus(@Param("jobId") Long jobId,@Param("subscriberStatusList") List<Byte> subscriberStatusList);
	
	// 案件IDのステータス情報カウントを取得する
	int countByJobIdAndSubscriberStatusIn(Long jobId,List<Byte> subscriberStatusList);
	
	// 案件IDのステータス情報かつステータス情報を取得する
	int countByJobIdAndSubscriberStatusInAndSettlementStatusIn(Long jobId,List<Byte> subscriberStatusList, List<Byte> settlementStatus);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT s FROM Subscriber s WHERE s.id IN(:subscriberIds) ")
	List<Subscriber> findByIdInWriteLock(@Param("subscriberIds") Collection<Long> subscriberIds);
	default List<Subscriber> findAllForUpdate(Collection<Long> subscriberIds) {
		return findByIdInWriteLock(subscriberIds);
	}

	//応募した全ての案件数
	@Query("SELECT COUNT(s) FROM Subscriber s WHERE s.profileCode = :profileCode AND s.subscriberStatus = 2")
    int numReceivedJobs(@Param("profileCode") String profileCode);

	//決済IDから応募者数を取得
	@Query("SELECT count(s.id) FROM Subscriber s WHERE s.settlementOrderId=:settlementOrderId")
	long numSubscriberByJobId(@Param("settlementOrderId") long settlementOrderId);
	
    //案件IDから応募者数を取得
    @Query("SELECT count(s.id) FROM Subscriber s WHERE s.job.id=:jobId AND s.subscriberStatus = 2 AND (s.settlementStatus = 2 OR s.settlementStatus = 1)")
    long numSubscriberBySettlementOrderJobId(@Param("jobId") long jobId);
    
    //案件IDから評価済み人数を取得
    @Query("SELECT count(s.id) FROM Subscriber s WHERE s.job.id=:jobId AND s.report IS NOT EMPTY"
            + " AND EXISTS (SELECT 1 FROM s.report r WHERE (r.evaluation>0 OR r.status=2) AND r.reporterType=1)")
    long numEvaluationCastBySettlementOrderJobId(@Param("jobId") long settlementOrderId);

	//決済IDから不参加人数を取得
	@Query("SELECT count(s.id) FROM Subscriber s WHERE s.settlementOrderId=:settlementOrderId AND s.report IS NOT EMPTY"
			+ " AND EXISTS (SELECT 1 FROM s.report r WHERE r.status=2 AND r.reporterType=1)")
	long numAbsence(@Param("settlementOrderId") long settlementOrderId);

	//決済IDから評価済み人数を取得
	@Query("SELECT count(s.id) FROM Subscriber s WHERE s.settlementOrderId=:settlementOrderId AND s.report IS NOT EMPTY"
			+ " AND EXISTS (SELECT 1 FROM s.report r WHERE (r.evaluation>0 OR r.status=2) AND r.reporterType=1)")
	long numEvaluationCast(@Param("settlementOrderId") long settlementOrderId);

	//案件IDとモデルIDから報告案件を取得
	@Query("SELECT s FROM Subscriber s WHERE s.job.id=:jobId AND s.model.userId=:modelId")
	Subscriber findSubscriberByJobIdAndModelId(@Param("jobId") long jobId,@Param("modelId") long modelId);

	//管理キャストが今月応募した件数を取得(オーガナイザー)
	@Query("SELECT count(s) FROM Subscriber s WHERE s.model.organizerId = :organizerId AND DATE_FORMAT(s.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	int numOrganizerMonthlyApplication(@Param("organizerId") long organizerId);

	//管理キャストが今月応募した件数を取得(エージェント)
	@Query("SELECT count(s) FROM Subscriber s WHERE s.model.agencyCode = :agencyCode AND DATE_FORMAT(s.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	int numAgentMonthlyApplication(@Param("agencyCode") String agencyCode);

	//管理キャストが今月起用された案件数を取得(オーガナイザー)
	@Query("SELECT count(distinct s.job.id) FROM Subscriber s WHERE s.model.organizerId = :organizerId AND s.subscriberStatus = 2 AND DATE_FORMAT(s.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	Integer numOrganizerMonthlyAppointmentJob(@Param("organizerId") long organizerId);

	//管理キャストが今月起用された案件数を取得(エージェント)
	@Query("SELECT count(distinct s.job.id) FROM Subscriber s WHERE s.model.agencyCode = :agencyCode AND s.subscriberStatus = 2 AND DATE_FORMAT(s.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	Integer numAgentMonthlyAppointmentJob(@Param("agencyCode") String agencyCode);

	//管理キャストが今月起用された件数を取得(オーガナイザー)
	@Query("SELECT count(s) FROM Subscriber s WHERE s.model.organizerId = :organizerId AND s.subscriberStatus = 2 AND DATE_FORMAT(s.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	int numOrganizerMonthlyAppointmentCast(@Param("organizerId") Long organizerId);

	//管理キャストが今月起用された件数を取得(エージェント)
	@Query("SELECT count(s) FROM Subscriber s WHERE s.model.agencyCode = :agencyCode AND s.subscriberStatus = 2 AND DATE_FORMAT(s.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	int numAgentMonthlyAppointmentCast(@Param("agencyCode") String agencyCode);

	//jobIdから決済されたオファーを取得
	@Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId AND s.settlementOrderId IS NOT NULL")
    List<Subscriber> findSettledSubscribersByJobId(@Param("jobId") long jobId);
	
    //事務局用当月応募案件起用数取得
    @Query(value = "SELECT IFNULL(COUNT(1), 0) as count FROM subscriber s INNER JOIN user um ON um.id = s.model_id INNER JOIN settlement_order so ON s.settlement_order_id = so.order_id INNER JOIN job j ON j.id = s.job_id INNER JOIN user u ON u.id = j.client_id WHERE um.user_status = 1 AND u.user_status = 1 AND DATE_FORMAT(so.transaction_datetime,'%Y%m') = :date ",nativeQuery = true)
    int numAdminMonthlyAppointment(@Param("date") String dateNum);

    //エージェント用当月応募案件起用数取得
    @Query(value = "SELECT COUNT(*) FROM subscriber s INNER JOIN settlement_order so ON s.settlement_order_id = so.order_id INNER JOIN model m ON s.model_id = m.user_id WHERE (DATE_FORMAT(so.transaction_datetime,'%Y%m') = DATE_FORMAT(CurDate(),'%Y%m')) AND m.agency_code = :agencyCode ",nativeQuery = true)
    int numAgentMonthlyAppointment(@Param("agencyCode")String agencyCode);

    //プロダクション用当月応募案件起用数取得
    @Query(value = "SELECT COUNT(*) FROM subscriber s INNER JOIN settlement_order so ON s.settlement_order_id = so.order_id INNER JOIN model m ON s.model_id = m.user_id WHERE (DATE_FORMAT(so.transaction_datetime,'%Y%m') = DATE_FORMAT(CurDate(),'%Y%m')) AND m.organizer_id = :organizerId ",nativeQuery = true)
    int numOrganizerMonthlyAppointment(@Param("organizerId")long organizerId);
    
    /*当月のキャスト全応募回数*/
    @Query(value = "SELECT IFNULL(COUNT(s.id), 0) FROM subscriber s INNER JOIN model m ON m.profile_code = s.profile_code INNER JOIN user u ON u.id = m.user_id INNER JOIN job j ON j.id = s.job_id WHERE DATE_FORMAT(s.register_datetime, '%Y%m') = :date AND u.user_status=1 " ,nativeQuery = true)
    int sumAllMonthlyApplicationCount(@Param("date") String dateNum);
    
    /*当月のキャスト全応募者数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT u.id), 0) FROM subscriber s INNER JOIN model m ON m.profile_code = s.profile_code INNER JOIN user u ON m.user_id = u.id INNER JOIN job j ON j.id = s.job_id WHERE DATE_FORMAT(s.register_datetime, '%Y%m') = :date AND u.user_status=1 " ,nativeQuery = true)
    int sumAllMonthlyApplicationCastCount(@Param("date") String dateNum);
    
    //プロフィールコードからJobIdを取得
    @Query(value = "SELECT Distinct s.job_id FROM subscriber s WHERE s.profile_code = :profileCode AND s.settlement_order_id IS NOT NULL", nativeQuery = true)
    List<Long> findSettledJobIdsByProfileCode(@Param("profileCode") String profileCode);

    //プロフィールコードからJobIdを取得
    @Query(value = "SELECT Distinct s.job_id FROM subscriber s WHERE s.profile_code = :profileCode AND s.settlement_order_id IS NOT NULL AND s.subscriber_status = 2 ", nativeQuery = true)
    List<BigInteger> findBigIntegerSettledJobIdsByProfileCode(@Param("profileCode") String profileCode);

    //プロフィールコードからsubscriberを取得
    @Query(value = "SELECT Distinct * FROM subscriber s WHERE s.profile_code = :profileCode AND s.settlement_order_id IS NOT NULL", nativeQuery = true)
    List<Subscriber> findSettledSubscribersByProfileCode(@Param("profileCode") String profileCode);

    /*全キャストの当月までの累計応募回数*/
    @Query(value = "SELECT IFNULL(COUNT(s.id), 0) as count FROM subscriber s INNER JOIN user u ON u.id = s.model_id INNER JOIN job j ON j.id = s.job_id WHERE u.user_status = 1 ",nativeQuery = true)
    int sumAllApplicationCount();
    
    /*全キャストの当月までの累計応募者数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT s.model_id), 0) as count FROM subscriber s INNER JOIN job j ON j.id = s.job_id INNER JOIN user u ON u.id = s.model_id WHERE u.user_status = 1 "
            ,nativeQuery = true)
    int sumAllApplicationCastCount();
    
    /*当月の全応募起用確定数*/
    @Query(value = "SELECT IFNULL(COUNT(s.id), 0) as count FROM subscriber s INNER JOIN user u ON u.id = s.model_id LEFT JOIN job j ON s.job_id = j.id INNER JOIN user uc ON uc.id = j.client_id WHERE uc.user_status = 1 AND u.user_status = 1 AND s.subscriber_status = 2 AND DATE_FORMAT(j.work_end_datetime, '%Y%m') = :date "
            ,nativeQuery = true)
    int sumMonthlyApplicationEstablishmentCount(@Param("date") String dateNum);
    
    /*募集の稼働予定者数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT s.model_id), 0) as count FROM subscriber s INNER JOIN user u ON u.id = s.model_id LEFT JOIN job j ON s.job_id = j.id INNER JOIN user uc ON uc.id = j.client_id WHERE uc.user_status = 1 AND u.user_status = 1 AND s.subscriber_status = 2 AND DATE_FORMAT(j.work_end_datetime, '%Y%m') = :date "
            ,nativeQuery = true)
    int sumMonthlyApplicationEstablishmentCastCount(@Param("date") String dateNum);
    
    /*全クライアントの累積起用確定募集件数*/
    @Query(value = "SELECT IFNULL(COUNT(s.id), 0) FROM subscriber s LEFT JOIN job j ON s.job_id = j.id INNER JOIN user uc ON uc.id = j.client_id INNER JOIN user um ON um.id = s.model_id WHERE uc.user_status = 1 AND um.user_status = 1 AND j.job_type = 0 AND s.subscriber_status = 2 "
            ,nativeQuery = true)
    int allApplicationEstablishmentCount();
    
    @Query("SELECT s FROM Subscriber s WHERE s.settlementOrderId = :settlementOrderId ORDER BY s.id")
    List<Subscriber> findBySettlementOrderId(@Param("settlementOrderId") long settlementOrderId);
    

    /* キャスト明細用稼働終了日が変更された応募者を取得 */
    @Query("SELECT s FROM Subscriber s WHERE s.subscriberStatus = 2 AND s.profileCode = :profileCode AND s.workEndDatetime IS NOT NULL ")
    List<Subscriber> findWorkEndDatetimeUpdate(@Param("profileCode") String profileCode);

    // 指定案件の指定profile-codeを持つ応募者を取得
    @Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId AND s.profileCode = :profileCode")
    Subscriber findSubscriberByJobIdAndProfileCode(@Param("jobId") long jobId, @Param("profileCode") String profileCode);
    
    // jobIdから合格の応募者一覧を取得
    @Query("SELECT s FROM Subscriber s WHERE s.job.id = :jobId AND s.subscriberStatus = 2")
    List<Subscriber> findByJobIdForReport(@Param("jobId") long jobId);

    /*キャスト：未完了状態の応募案件数*/
    @Query(value = "SELECT COUNT(*) FROM subscriber s WHERE s.profile_code = :profileCode AND ((s.subscriber_status = 2 AND s.settlement_order_id IS NOT NULL AND (SELECT COUNT(*) FROM report r WHERE r.subscriber_id = s.id) <> 2) OR s.subscriber_status = 0 OR s.subscriber_status = 3)" ,nativeQuery = true)
    Integer numNotCompletedJobsByProfileCode(@Param("profileCode") String profileCode);

	/* 削除対象Subscriberを削除 */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE s FROM subscriber s inner join "
			+ "(SELECT id FROM job WHERE approval_status=0 AND register_datetime < DATE_FORMAT(now() - interval 90 day,'%Y%m%d') AND job_type=0) j "
			+ "on j.id = s.job_id"
			, nativeQuery = true)
	void deletePastSubscriber();

	/* 未通知かつステータス変更していない応募者を取得 */
	@Transactional
	@Query(value = "SELECT * FROM subscriber WHERE subscriber_status = 0 AND is_notified = 0" ,nativeQuery = true)
	List<Subscriber> findNotNotifiedSubscriber();

	/* 応募者を通知済みに更新 */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "UPDATE subscriber SET is_notified = 1 WHERE id IN :subscribers" ,nativeQuery = true)
	void updateNotified(@Param("subscribers") List<Long> subscribers);

	@Query(value= "SELECT s.id, s.movie FROM job j INNER JOIN subscriber s ON j.id = s.job_id WHERE j.work_end_datetime <= date_sub(now(), INTERVAL 30 DAY) AND s.movie IS NOT NULL", nativeQuery = true)
	List<Object[]> findSubscriberListFinished();

	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "UPDATE subscriber SET movie = null WHERE id = :id" ,nativeQuery = true)
	void updateMovieNull(@Param("id") Long id);

	/* AnHV - Update movie to converted movie name */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "UPDATE subscriber SET movie = :movie WHERE id = :id" ,nativeQuery = true)
	void updateMovie(@Param("id") long id, @Param("movie") String movie);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE subscriber SET candidate_flag = :candidateFlag WHERE id = :id", nativeQuery = true)
    void updateCandidateFlag(@Param("id") long id, @Param("candidateFlag") byte candidateFlag);

	@Query(value = "SELECT DISTINCT s.job_id FROM subscriber s LEFT JOIN settlement_order so ON s.settlement_order_id = so.order_id WHERE s.subscriber_status = 2  AND (s.settlement_status = 1 OR s.settlement_status = 2) AND (so.status = 1 OR so.status = 2) AND s.job_id IN (:jobIds)", nativeQuery = true)
	List<BigInteger> getPaidJobByJobId(@Param("jobIds") List<Long> jobIds);

	/* Get subscriber country */
	@Query("SELECT s.model.country FROM Subscriber s WHERE s.id = :subscriberId")
	String getSubscriberCountry(@Param("subscriberId") long subscriberId);

	@Query(value = "select *\n" +
			"from subscriber s\n" +
			"where s.job_id = :jobId and s.model_id = :modelId",
			nativeQuery = true)
	Subscriber findByJobIdAndModelId(@Param("jobId") Long jobId, @Param("modelId") Long modelId);

	@Query(value = "select s.id from subscriber s where s.job_id = :jobId and s.model_id = :modelId", nativeQuery = true)
	Long getId(@Param("jobId") Long jobId, @Param("modelId") Long modelId);

	@Query(value = "SELECT u.email FROM Subscriber s JOIN User u ON s.modelId = u.id WHERE s.id = :subscriberId")
	Optional<String> getEmailSubscriber(@Param("subscriberId") long subscriberId);

	@Query(value = "SELECT new jp.cloudcasting.bijin.portal.dto.CastInfoDto(u.id, u.email) FROM Subscriber s JOIN User u ON s.modelId = u.id WHERE s.id in :subscriberIds")
	List<CastInfoDto> getEmailSubscriber(@Param("subscriberIds") List<Long> subscriberIds);

	@Query(value = "SELECT so.transaction_datetime FROM subscriber s INNER JOIN settlement_order so ON s.settlement_order_id = so.order_id WHERE s.job_id = :jobId AND s.model_id = :modelId limit 1", nativeQuery = true)
	Date getPaymentTransactionTimeByCast(@Param("jobId") Long jobId, @Param("modelId") Long modelId);

	@Query(value = "SELECT s.settlementOrderId FROM Subscriber s WHERE s.id = :subscriberId")
	Byte getSettlementStatusById(@Param("subscriberId") Long subscriberId);
}
