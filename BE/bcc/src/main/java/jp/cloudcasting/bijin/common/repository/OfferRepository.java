package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;


/**
 * offer テーブルリポジトリ
 */
public interface OfferRepository extends JpaRepository<Offer, Long>, JpaSpecificationExecutor<Offer> {
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 6 ORDER BY o.id DESC")
	Page<Offer> findViewableOffersForReceiver(@Param("userId") long userId, Pageable pageRequest);
	
	/* モデルIDが一致しているステータスが7以上のオファー取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 7 ORDER BY o.id DESC")
	Page<Offer> findViewableOffersMessageForReceiver(@Param("userId") long userId, Pageable pageRequest);
	
	/* モデルIDが一致しているステータスが7以上のオファーのリスト取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 7 ORDER BY o.id DESC")
	List<Offer> findViewableOffersListMessageForReceiver(@Param("userId") long userId);
	
	/* cast:メッセージ一覧 モデルIDが一致している不合格を含めたオファーのリスト取得(CC-110) */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND (o.status >= 7 or o.status in (2,3,4)) ORDER BY o.id DESC")
	List<Offer> findOfferMessagesByUser(@Param("userId") long userId);
	
	/* モデルIDが一致しているステータスが0,1,5（adminが承認前or否認）以外の オファーのリスト取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status NOT IN (0,1,5) ")
	List<Offer> findOffersHistoryListMessageForReceiver(@Param("userId") long userId);
	
	/* モデルIDが一致しているステータスが成立（10）のオファーのリスト取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status = 10 ")
	List<Offer> findOffersHistoryListPaymentMessageForReceiver(@Param("userId") long userId);

	/* モデルIDが一致しているステータスが応募中（6,7,8,9）のオファーのリスト取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status IN (6,7,8,9) AND o.job.recruitmentStartDatetime <= now() AND o.job.recruitmentEndDatetime >= now()")
	List<Offer> findOffersHistoryListOfferedForReceiver(@Param("userId") long userId);
	
	/* モデルIDが一致しているステータスが検討中（7,9）のオファーのリスト取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status IN (7,9) AND o.job.recruitmentStartDatetime <= now() AND o.job.recruitmentEndDatetime >= now()")
	List<Offer> findOffersHistoryListPendingForReceiver(@Param("userId") long userId);
	
	/* モデルIDが一致している不成立のオファーのリスト取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status IN (2,3,4) ")
	List<Offer> findOffersHistoryListFailureForReceiver(@Param("userId") long userId);

	/* モデルIDとステータスが一致しているリスト取得 */
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status =:status ")
	List<Offer> findOffersHistoryListMatchMessageForReceiver(@Param("userId") long userId,@Param("status") byte status);
	
    //オファーIDからオファーを取得
    @Query("SELECT o FROM Offer o WHERE o.id IN (:offerIds)")
    List<Offer> findOffersByOfferIds(@Param("offerIds") List<Long> offerIds);
	
	/* クライアントIDが一致しているものすべてのオファー取得 */
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId ORDER BY o.id DESC")
    Page<Offer> findOffersBySubmitterId(@Param("userId") long userId, Pageable pageRequest);
	
	/* クライアントIDが一致しているものすべてのオファータレント(オファー一部)取得 */
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.userByReceiverId.typeId = 4 ORDER BY o.id DESC")
    Page<Offer> findOfferTalentsBySubmitterId(@Param("userId") long userId, Pageable pageRequest);
	
	/* クライアントIDが一致しているものすべてのオファーモデル (オファー一部)取得　*/
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.userByReceiverId.typeId = 2 ORDER BY o.id DESC")
    Page<Offer> findOfferModelsBySubmitterId(@Param("userId") long userId, Pageable pageRequest);
	
	/*クライアント用オファーステータス一致オファー*/
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.status = :status ORDER BY o.id DESC")
	Page<Offer> findOffersByStatus(@Param("userId") long userId, @Param("status") byte status,Pageable pageRequest);
	
	/*決済が完了されている指名オファーを取得する*/
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.settlementOrder.status = :status ORDER BY o.id DESC")
	Page<Offer> findOffersBySettlementStatus(@Param("userId") long userId, @Param("status") byte status,Pageable pageRequest);
	
	/*決済が完了されている指名オファーを除外して取得する*/
	@Query("SELECT o FROM Offer o WHERE NOT EXISTS (SELECT s FROM SettlementOrder s WHERE s.status = :status AND s.offer.id = o.id) AND o.userBySubmitterId.id = :userId ORDER BY o.id DESC")
	Page<Offer> findOffersBySettlementStatus2(@Param("userId") long userId, @Param("status") byte status,Pageable pageRequest);
	
	@Query("SELECT o FROM Offer o WHERE o.status = :status ORDER BY o.id DESC")
	Page<Offer> findOffersByStatus(@Param("status") byte status,Pageable pageRequest);
	
	@Query("SELECT o FROM Offer o WHERE o.status >= 2 AND o.status <= 4 ORDER BY o.id DESC")
	Page<Offer> findFailureOffers(Pageable pageRequest);
	
	@Query("SELECT o FROM Offer o WHERE o.status >= 7 AND o.status <= 9 ORDER BY o.id DESC")
	Page<Offer> findReviewOffers(Pageable pageRequest);
	
	/*クライアント用不成立オファー*/
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.status >= 2 AND o.status <= 4 ORDER BY o.id DESC")
	Page<Offer> findFailureOffersSubmitter(@Param("userId") long userId,Pageable pageRequest);
	
	/*クライアント用検討中オファー*/
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.status >= 7 AND o.status <= 9 ORDER BY o.id DESC")
	Page<Offer> findReviewOffersSubmitter(@Param("userId") long userId,Pageable pageRequest);
	
	/*オファーの受け先用オファーステータス一致オファー*/
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status = :status ORDER BY o.id DESC")
	Page<Offer> findOffersByStatusReceiver(@Param("userId") long userId,@Param("status") byte status,Pageable pageRequest);
	
	/*オファーの受け先用不成立オファー*/
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 2 AND o.status <= 4 ORDER BY o.id DESC")
	Page<Offer> findFailureOffersReceiver(@Param("userId") long userId,Pageable pageRequest);
	
	/*オファーの受け先用検討中オファー*/
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 7 AND o.status <= 9 ORDER BY o.id DESC")
	Page<Offer> findReviewOffersReceiver(@Param("userId") long userId,Pageable pageRequest);
	
	/*オファーの受け先用タレントorモデルソート*/
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId ORDER BY o.userByReceiverId.id ASC")
	Page<Offer> offersReceiverSortForSubmitter(@Param("userId") long userId,Pageable pageRequest);
	
	/*オファーの受け先用クライアントごとソート*/
	@Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId ORDER BY o.userBySubmitterId.id ASC")
	Page<Offer> offersSubmitterSortForReceiver(@Param("userId") long userId,Pageable pageRequest);
	
	/*オファーのタレントorモデルソート*/
	@Query("SELECT o FROM Offer o ORDER BY o.userByReceiverId.id ASC")
	Page<Offer> offersReceiverSort(Pageable pageRequest);
	
	/*オファーのクライアントごとソート*/
	@Query("SELECT o FROM Offer o ORDER BY o.userBySubmitterId.id ASC")
	Page<Offer> findOffersSubmitterSort(Pageable pageRequest);
	
	
	/* クライアントIDが一致しているものすべてのオファー取得 */
	@Query("SELECT o FROM Offer o WHERE o.userBySubmitterId.id = :userId ORDER BY o.userByReceiverId ASC")
    Page<Offer> findOfferCastSort(@Param("userId") long userId, Pageable pageRequest);
	
	/* すべてのオファーリスト取得(CSV出力用) */
	@Query("SELECT o FROM Offer o")
	List<Offer> findAllOfferList();
		
	// get offer that can change status for specific model
	@Query("SELECT COUNT(o) FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 6 AND o.status <= 9 AND o.job.recruitmentStartDatetime <= now() AND o.job.recruitmentEndDatetime >= now() ")
	int numCanChangeStatus(@Param("userId") long userId);	
	
	// get unread offer messages for specific model
	@Query("SELECT COUNT(o) FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 6 AND o.status <= 9 AND o.messages IS NOT EMPTY AND (SELECT COUNT(m) FROM o.messages m WHERE m.receiverId = o.userByReceiverId.id AND m.readFlg = 0) > 0")
	int numUnreadOfferMessages(@Param("userId") long userId);		
	
	// タレント、オファーから送信された未読のメッセージ数の取得
	@Query("SELECT COUNT(o) FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.status >= 6 AND o.status <= 9 AND o.messages IS NOT EMPTY AND (SELECT COUNT(m) FROM o.messages m WHERE m.receiverId = o.userBySubmitterId.id AND m.readFlg = 0 AND m.receiverType = 1) > 0")
	int numUnreadOfferMessagesByClientId(@Param("userId") long userId);
	
	// タレントから送信された未読のメッセージ数を取得
	@Query("SELECT COUNT(o) FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.userByReceiverId.typeId = 4 AND o.status >= 6 AND o.messages IS NOT EMPTY AND (SELECT COUNT(m) FROM o.messages m WHERE m.receiverId = o.userBySubmitterId.id AND m.readFlg = 0 AND m.receiverType = 1) > 0")
	int numUnreadOfferMessagesTarentByClientId(@Param("userId") long userId);
		
	// モデルから送信された未読のメッセージ数を取得
	@Query("SELECT COUNT(o) FROM Offer o WHERE o.userBySubmitterId.id = :userId AND o.userByReceiverId.typeId = 2 AND o.status >= 6 AND o.messages IS NOT EMPTY AND (SELECT COUNT(m) FROM o.messages m WHERE m.receiverId = o.userBySubmitterId.id AND m.readFlg = 0 AND m.receiverType = 1) > 0")
	int numUnreadOfferMessagesModelByClientId(@Param("userId") long userId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT o FROM Offer o WHERE o.id IN(:offerIds) ")
	List<Offer> findByIdInWriteLock(@Param("offerIds") Collection<Long> offerIds);
	default List<Offer> findAllForUpdate(Collection<Long> offerIds) {
		return findByIdInWriteLock(offerIds);
	}

	//指名を受けて成立したオファー件数
	@Query("SELECT COUNT(o) FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status = 10")
	int numReceivedOffers(@Param("userId") long userId);

	//決済IDからキャスト数を取得
	@Query("SELECT count(o.id) FROM Offer o WHERE o.settlementOrderId=:settlementOrderId")
	long numOfferByJobId(@Param("settlementOrderId") long settlementOrderId);
	
    //案件IDからキャスト数を取得
    @Query("SELECT count(o.id) FROM Offer o WHERE o.job.id=:jobId AND o.status = 10")
    long numOfferBySettlementOrderJobId(@Param("jobId") long jobId);
    
    //案件IDから評価済み人数を取得
    @Query("SELECT count(o.id) FROM Offer o WHERE o.job.id=:jobId AND o.report IS NOT EMPTY"
            + " AND EXISTS (SELECT 1 FROM o.report r WHERE (r.evaluation>0 OR r.status=2) AND r.reporterType=1)")
    long numEvaluationCastBySettlementOrderJobId(@Param("jobId") long jobId);

	//決済IDから不参加人数を取得
	@Query("SELECT count(o.id) FROM Offer o WHERE o.settlementOrderId=:settlementOrderId AND o.report IS NOT EMPTY "
			+ " AND EXISTS (SELECT 1 FROM o.report r WHERE r.status=2 AND r.reporterType=1)")
	long numAbsence(@Param("settlementOrderId") long settlementOrderId);

	//決済IDから評価済み人数を取得
	@Query("SELECT count(o.id) FROM Offer o WHERE o.settlementOrderId=:settlementOrderId AND o.report IS NOT EMPTY"
			+ " AND EXISTS (SELECT 1 FROM o.report r WHERE (r.evaluation>0 OR r.status=2) AND r.reporterType=1)")
	long numEvaluationCast(@Param("settlementOrderId") long settlementOrderId);

	//案件IDとモデルIDから報告案件を取得
	@Query("SELECT o FROM Offer o WHERE o.job.id=:jobId AND o.userByReceiverId.id=:modelId")
	Offer findOfferByJobIdAndModelId(@Param("jobId") long jobId,@Param("modelId") long modelId);

    //オファーIDからオファーを取得
    @Query("SELECT o FROM Offer o WHERE o.job.id = :jobId AND o.id IN (:offerIds)")
    List<Offer> findOfferBatchToMessage(@Param("jobId") long jobId, @Param("offerIds") List<Long> offerIds);

	//下書き以外のオファーを取得
	@Query("SELECT o FROM Offer o WHERE o.status >= 0")
	List<Offer> findAllOffer();

	//該当する案件IDを持つ下書き以外のオファーを取得
	@Query("SELECT o FROM Offer o WHERE o.status >= 0 AND o.job.id = :jobId")
	List<Offer> findDesignationJobForJobIdList(@Param("jobId") long jobId);
    
    // 案件IDのステータス情報カウントを取得する
    int countByJobIdAndStatusIn(Long jobId,List<Byte> subscriberStatusList);

    //jobIdからオファーを取得
    @Query("SELECT o FROM Offer o WHERE o.job.id = :jobId")
    List<Offer> findByJobId(@Param("jobId") long jobId);

    //jobIdからオファー件数を取得
    @Query("SELECT COUNT(o) FROM Offer o WHERE o.job.id = :jobId")
    int countByJobId(@Param("jobId") long jobId);

	//管理キャストが今月起用された案件数を取得(オーガナイザー)
	@Query("SELECT count(distinct o.job.id) FROM Offer o WHERE o.talent.organizerId = :organizerId AND o.status = 10 AND DATE_FORMAT(o.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
    Integer numOrganizerMonthlyAppointmentJob(@Param("organizerId")long organizerId);

	//管理キャストが今月起用された案件数を取得(エージェント)
	@Query("SELECT count(distinct o.job.id) FROM Offer o WHERE o.talent.agencyCode = :agencyCode AND o.status = 10 AND DATE_FORMAT(o.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	Integer numAgentMonthlyAppointmentJob(@Param("agencyCode")String agencyCode);

	//管理キャストが今月起用された件数を取得(オーガナイザー)
	@Query("SELECT count(o) FROM Offer o WHERE o.talent.organizerId = :organizerId AND o.status = 10 AND DATE_FORMAT(o.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	int numOrganizerMonthlyAppointmentCast(@Param("organizerId")long organizerId);

	//管理キャストが今月起用された件数を取得(エージェント)
	@Query("SELECT count(o) FROM Offer o WHERE o.talent.agencyCode = :agencyCode AND o.status = 10 AND DATE_FORMAT(o.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m')")
	int numAgentMonthlyAppointmentCast(@Param("agencyCode")String agencyCode);

	//プロフィールコードとjobIdが一致している指名オファーを取得
	@Query("SELECT o FROM Offer o WHERE o.talent.profileCode = :profileCode AND o.job.id = :jobId")
    Offer findBySameOffersCheck(@Param("jobId")long jobId, @Param("profileCode")String profileCode);

	@Query("SELECT o FROM Offer o WHERE o.job.id = :jobId")
	List<Offer> updateOfferStatus(@Param("jobId") long jobId);

    //jobIdから決済されたオファーを取得
    @Query("SELECT o FROM Offer o WHERE o.job.id = :jobId AND o.settlementOrderId IS NOT NULL")
    List<Offer> findSettledOffersByJobId(@Param("jobId") long jobId);

  /* agencyCodeを持つキャストが未判定のオファー数を取得する */
  @Query(value = "SELECT COUNT(*) FROM offer o WHERE EXISTS (SELECT * FROM model t WHERE t.agency_code = :agencyCode AND t.user_id = o.receiver_id) AND o.status = 6",nativeQuery = true)
  int findJobIdByCastAgencyCodeForOffer(@Param("agencyCode") String agencyCode);

  /* organizerIdを持つキャストが未判定のオファー数を取得する */
  @Query(value = "SELECT COUNT(*) FROM offer o WHERE EXISTS (SELECT * FROM model t WHERE t.organizer_id = :organizerId AND t.user_id = o.receiver_id) AND o.status = 6",nativeQuery = true)
  int findJobIdByCastOrganizerIdForOffer(@Param("organizerId") long organizerId);
    
    //事務局用当月指名案件起用数取得
    @Query(value = "SELECT IFNULL(COUNT(1), 0) as count FROM offer o INNER JOIN user um ON um.id = o.receiver_id INNER JOIN user u ON u.id = o.submitter_id INNER JOIN settlement_order so ON o.settlement_order_id = so.order_id INNER JOIN job j ON j.id = o.job_id WHERE um.user_status = 1 AND u.user_status = 1 AND DATE_FORMAT(so.transaction_datetime,'%Y%m') = :date",nativeQuery = true)
    int numAdminMonthlyAppointment(@Param("date") String dateNum);

    //エージェント用当月指名案件起用数取得
    @Query(value = "SELECT COUNT(*) FROM offer o INNER JOIN settlement_order so ON o.settlement_order_id = so.order_id INNER JOIN model m ON o.receiver_id = m.user_id WHERE (DATE_FORMAT(so.transaction_datetime,'%Y%m') = DATE_FORMAT(CurDate(),'%Y%m')) AND m.agency_code = :agencyCode ",nativeQuery = true)
    int numAgentMonthlyAppointment(@Param("agencyCode")String agencyCode);

    //プロダクション用当月指名案件起用数取得
    @Query(value = "SELECT COUNT(*) FROM offer o INNER JOIN settlement_order so ON o.settlement_order_id = so.order_id INNER JOIN model m ON o.receiver_id = m.user_id WHERE (DATE_FORMAT(so.transaction_datetime,'%Y%m') = DATE_FORMAT(CurDate(),'%Y%m')) AND m.organizer_id = :organizerId ",nativeQuery = true)
    int numOrganizerMonthlyAppointment(@Param("organizerId")long organizerId);
    
    /*当月の全指名された回数*/
    @Query(value = "SELECT IFNULL(COUNT(o.id), 0) as count FROM offer o INNER JOIN model m ON m.user_id = o.receiver_id INNER JOIN user u ON u.id = m.user_id INNER JOIN job j ON j.id = o.job_id WHERE DATE_FORMAT(o.request_date, '%Y%m') = :date AND o.status IS NOT NULL AND u.user_status=1 " ,nativeQuery = true)
    int sumAllMonthlyDesignationCount(@Param("date") String dateNum);
    
    /*当月の全指名された人数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT u.id), 0) as count FROM offer o INNER JOIN model m ON m.user_id = o.receiver_id INNER JOIN user u ON m.user_id = u.id INNER JOIN job j ON j.id = o.job_id WHERE DATE_FORMAT(o.request_date, '%Y%m') = :date AND u.user_status=1 " ,nativeQuery = true)
    int sumAllMonthlyDesignationCastCount(@Param("date") String dateNum);
    
    //ユーザIDから案件IDを取得
    @Query(value = "SELECT Distinct o.job_id FROM offer o WHERE o.receiver_id = :userId AND o.settlement_order_id IS NOT NULL",nativeQuery = true)
    List<Long> findSettledJobIdsByUserId(@Param("userId") long userId);

    //ユーザIDからofferを取得
    @Query(value = "SELECT Distinct * FROM offer o WHERE o.receiver_id = :userId AND o.settlement_order_id IS NOT NULL",nativeQuery = true)
    List<Offer> findSettledOffersByUserId(@Param("userId") long userId);

    //ユーザIDから案件IDを取得
    @Query(value = "SELECT Distinct o.job_id FROM offer o WHERE o.receiver_id = :userId AND o.settlement_order_id IS NOT NULL AND o.status >= 8 ",nativeQuery = true)
    List<BigInteger> findBigIntegerSettledJobIdsByUserId(@Param("userId") long userId);
    
    /*全クライアントの登録された累積指名案件数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT o.job_id), 0) as count FROM offer o INNER JOIN user u ON u.id = o.submitter_id INNER JOIN job j ON j.id = o.job_id WHERE o.status IS NOT NULL AND o.status >= 0 AND u.user_status=1 "
         ,nativeQuery = true)
    int sumAllDesignationCount();
    
    /*指定アライアンスに属する全クライアントの登録された累積指名案件数*/
    @Query(value = "SELECT COUNT(DISTINCT o.job_id) FROM offer o INNER JOIN user u ON u.id = o.submitter_id INNER JOIN job j ON j.id = o.job_id WHERE o.status IS NOT NULL AND o.status >= 0 AND u.alliance_id = :allianceId AND u.user_status=1 "
         ,nativeQuery = true)
    Integer sumAllAllianceDesignationCount(@Param("allianceId") long allianceId);
    
    /*全キャストの当月までの累計指名された回数*/
    @Query(value = "SELECT IFNULL(COUNT(o.id), 0) as count FROM offer o INNER JOIN job j ON j.id = o.job_id INNER JOIN user u ON u.id = o.receiver_id WHERE u.user_status = 1 "
            ,nativeQuery = true)
    int sumAllCastDesignationCount();
    
    /*全キャストの当月までの累計指名された人数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT o.receiver_id), 0) as count FROM offer o INNER JOIN job j ON j.id = o.job_id INNER JOIN user u ON u.id = o.receiver_id WHERE u.user_status = 1 "
            ,nativeQuery = true)
    int sumAllDesignationCastCount();
    
    /*当月の全指名確定数*/
    @Query(value = "SELECT IFNULL(COUNT(o.id), 0) as count FROM offer o INNER JOIN user u ON u.id = o.receiver_id LEFT JOIN job j ON o.job_id = j.id INNER JOIN user uc ON uc.id = j.client_id WHERE uc.user_status = 1 AND u.user_status = 1 AND o.status >= 8 AND DATE_FORMAT(j.work_end_datetime, '%Y%m') = :date "
            ,nativeQuery = true)
    int sumMonthlyDesignationEstablishmentCount(@Param("date") String dateNum);
    
    /*指名の稼働予定者数*/
    @Query(value = "SELECT IFNULL(COUNT(DISTINCT o.receiver_id), 0) as count FROM offer o INNER JOIN user uc ON uc.id = o.submitter_id INNER JOIN user u ON u.id = o.receiver_id LEFT JOIN job j ON o.job_id = j.id WHERE uc.user_status = 1 AND u.user_status = 1 AND o.status >= 8 AND DATE_FORMAT(j.work_end_datetime, '%Y%m') = :date "
            ,nativeQuery = true)
    int sumMonthlyDesignationEstablishmentCastCount(@Param("date") String dateNum);
    
    /*全クライアントの累積起用確定指名件数*/
    @Query(value = "SELECT IFNULL(COUNT(o.id), 0) as count FROM offer o INNER JOIN user um ON um.id = o.receiver_id INNER JOIN user uc ON uc.id = o.submitter_id LEFT JOIN job j ON o.job_id = j.id WHERE um.user_status = 1 AND uc.user_status = 1 AND j.job_type=1 AND o.status >= 8 "
            ,nativeQuery = true)
    int allDesignationEstablishmentCount();

    /* 年月で全クライアントの登録された今月の指名案件数を絞り込み */
    @Query(value = "SELECT IFNULL(SUM((SELECT COUNT(o.id) FROM offer o LEFT JOIN job j ON o.job_id = j.id WHERE o.status >= 0 AND DATE_FORMAT(j.register_datetime, '%Y%m') = :date AND o.submitter_id = c.user_id )), 0) FROM client c LEFT JOIN user u ON c.user_id=u.id WHERE u.user_status=1 ",nativeQuery = true)
    int sumSearchMonthlyDesignationCount(@Param("date") String dateNum);

    @Query("SELECT o FROM Offer o WHERE o.settlementOrderId = :settlementOrderId ORDER BY o.id")
    List<Offer> findBySettlementOrderId(@Param("settlementOrderId") long settlementOrderId);

    /* キャスト明細用稼働終了日が変更されたオファーを取得 */
    @Query("SELECT o FROM Offer o WHERE o.userByReceiverId.id = :userId AND o.status >= 8 AND o.workEndDatetime IS NOT NULL ")
    List<Offer> findWorkEndDatetimeUpdate(@Param("userId") long userId);
    
    // 指定案件の指定user-idを持つ応募者を取得
    @Query("SELECT o FROM Offer o WHERE o.job.id = :jobId AND o.userByReceiverId.id = :receiverId")
    Offer findOfferByJobIdAndUserId(@Param("jobId") long jobId, @Param("receiverId") long receiverId);

    /*キャスト：未完了状態の指名案件数*/
    @Query(value = "SELECT COUNT(*) FROM offer o WHERE o.receiver_id = :userId AND ((o.status = 10 AND (SELECT COUNT(*) FROM report r WHERE r.offer_id = o.id) <> 2) OR o.status = 6 OR o.status = 7 OR o.status = 8 OR o.status = 9)",nativeQuery = true)
    Integer numNotCompletedOffersByUserId(@Param("userId") long userId);

	/* 削除対象Offerを削除 */
	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE o FROM offer o inner join "
			+ "(SELECT id FROM job WHERE approval_status=0 AND register_datetime < DATE_FORMAT(now() - interval 90 day,'%Y%m%d') AND job_type=1) j "
			+ "on j.id = o.job_id"
			, nativeQuery = true)
	void deletePastOffer();

	@Query(value = "SELECT o.status FROM offer o WHERE o.id = :offerId", nativeQuery = true)
	Byte getOfferStatus(@Param("offerId") long offerId);

	@Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "UPDATE offer SET candidate_flag = :candidateFlag WHERE id = :id" ,nativeQuery = true)
	void updateCandidateFlag(@Param("id") long id,@Param("candidateFlag") byte candidateFlag);

	/* Get model country by offer */
	@Query("SELECT o.talent.country FROM Offer o WHERE o.id = :offerId")
	String getModelCountry(@Param("offerId") long offerId);

	@Query("SELECT id FROM Offer o WHERE o.job.id=:jobId AND o.userByReceiverId.id=:modelId")
	Long getId(@Param("jobId") long jobId,@Param("modelId") long modelId);

	@Query(value = "SELECT so.transaction_datetime FROM offer o INNER JOIN settlement_order so ON o.settlement_order_id = so.order_id WHERE o.job_id = :jobId AND o.receiver_id = :modelId limit 1", nativeQuery = true)
	Date getPaymentTransactionTimeByCast(@Param("jobId") Long jobId, @Param("modelId") Long modelId);

	@Query(value = "SELECT o.serviceCastFee FROM Offer o WHERE o.id = :offerId")
	Float getServiceCastFeeById(Long offerId);
}
