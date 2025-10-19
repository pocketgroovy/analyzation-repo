package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.portal.Constants;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * service テーブルリポジトリ
 */
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

	@Query("SELECT j FROM Job j WHERE j.approvalStatus >= 1 ORDER BY j.id DESC")
	Page<Job> findAll(Pageable pageRequest);
	
	//Client TOP 進行中のオファー取得
	@Query(value="SELECT * FROM job j WHERE j.delete_flg = 0 AND j.approval_status IN (0, 1, 2) AND report_flag = 0 AND j.client_id = :clientId ORDER BY j.register_datetime DESC LIMIT 2", nativeQuery = true)
	List<Job> getListByClientTop(@Param("clientId") long clientId);
	
	/* 未判定、検討中の応募者がいる案件の取得 */
	@Query("SELECT j FROM Job j WHERE EXISTS (SELECT s FROM Subscriber s WHERE (s.subscriberStatus = 3 OR s.subscriberStatus = 0) AND s.job = j.id) AND j.clientId = :clientId ORDER BY j.id DESC")
    List<Job> findBySubscriberStatus(@Param("clientId") long clientId);

	/* 承認済みで掲載期限がまだ残っている案件 */
	@Query("SELECT j FROM Job j WHERE j.approvalStatus = :approval AND j.recruitmentStartDatetime <= now() AND j.recruitmentEndDatetime >= now() ORDER BY j.id DESC")
    Page<Job> findByJobsPosting(@Param("approval") byte approval, Pageable pageRequest);

	/* 承認済みで掲載期限がまだ残っている案件(応募済案件を除外) */
	@Query("SELECT j FROM Job j WHERE NOT EXISTS (SELECT s FROM Subscriber s WHERE s.profileCode = :profile AND s.job = j.id) AND j.approvalStatus = :approval AND j.recruitmentStartDatetime <= now() AND j.recruitmentEndDatetime >= now() ORDER BY j.id DESC")
    Page<Job> findByJobsPosting(@Param("profile") String profile, @Param("approval") byte approval, Pageable pageRequest);

	/* 選考結果発表日前日の案件 */
	@Query(value = "SELECT * FROM job WHERE (approval_status = 1 OR approval_status = 2) AND selection_announcement >= now() AND selection_announcement <= DATE_ADD(now(),interval 1 day) ORDER BY id DESC",nativeQuery = true)
    List<Job> findByrecruitmentEndDatetime();

	/* 稼働終了日から７日経過し、かつ評価済みになっていない案件 */
	@Query(value = "SELECT * FROM job WHERE approval_status = 2 AND work_end_datetime <= DATE_ADD(now(),interval -7 day) AND report_flag = 0",nativeQuery = true)
    List<Job> findIncompleateReport();

	/* 未判定もしくは検討中の応募者がいる選考結果発表日から2週間以上経過した案件 */
	@Query(value = "SELECT * FROM job WHERE EXISTS (SELECT * FROM subscriber WHERE (subscriber_status = 3 OR subscriber_status = 0) AND subscriber.job_id = job.id) AND selection_announcement <= DATE_SUB(now(),interval 14 day) ORDER BY id DESC",nativeQuery = true)
    List<Job> findByselectionAnnouncement();

	@Query("SELECT CASE WHEN COUNT(j) > 0 THEN true ELSE false END FROM Job j WHERE NOT EXISTS (SELECT s FROM Subscriber s WHERE s.profileCode = :profileCode AND s.job = j.id) AND j.approvalStatus = 2 AND j.recruitmentStartDatetime <= now() AND j.recruitmentEndDatetime >= now() AND j.id = :jobId")
	boolean canApply(@Param("profileCode") String profileCode, @Param("jobId") long jobId);

	/* 承認済みで掲載期限がまだ残っている案件を都道府県別に絞り込む */
	@Query("SELECT j FROM Job j WHERE NOT EXISTS (SELECT s FROM Subscriber s WHERE s.profileCode = :profile AND s.job = j.id) AND (:prefectureId = locate('1',j.workPrefectureId, :prefectureId)) AND j.approvalStatus = :approval AND j.recruitmentStartDatetime <= now() AND j.recruitmentEndDatetime >= now() ORDER BY j.id DESC")
	Page<Job> findByJobsSearchArea(@Param("profile") String profile, @Param("prefectureId") int prefectureId, @Param("approval") byte approval, Pageable pageRequest);

	/* すべての案件リスト取得(CSV出力用) */
	@Query("SELECT j FROM Job j WHERE j.approvalStatus >= 1 AND j.jobType = 0")
	List<Job> findAllJobList();

	// get jobs that specific model can apply
	@Query("SELECT COUNT(j) FROM Job j WHERE NOT EXISTS (SELECT s FROM Subscriber s WHERE s.profileCode = :profile AND s.job = j.id) AND j.approvalStatus = :approval AND j.recruitmentStartDatetime <= now() AND j.recruitmentEndDatetime >= now() ")
	int numCanApplyJobs(@Param("profile") String profile, @Param("approval") byte approval);

    /* agencyCodeを持つキャストが起用された案件のIDを取得する */
    @Query(value = "SELECT id FROM job j WHERE EXISTS (SELECT * FROM subscriber s WHERE EXISTS (SELECT * FROM model m WHERE m.agency_code = :agencyCode AND m.user_id = s.model_id) AND s.job_id = j.id AND s.subscriber_status = 2 AND NOT (s.settlement_order_id IS NULL) ) OR EXISTS (SELECT * FROM offer o WHERE EXISTS (SELECT * FROM model t WHERE t.agency_code = :agencyCode AND t.user_id = o.receiver_id) AND o.job_id = j.id AND o.status = 10)",nativeQuery = true)
    List<Long> findJobIdByCastAgencyCode(@Param("agencyCode") String agencyCode);

    /* agencyCodeを持つキャストが起用された案件のIDを取得し、かつキャスト名で案件を絞り込む */
    @Query(value = "SELECT id FROM job j WHERE EXISTS (SELECT * FROM subscriber s WHERE EXISTS (SELECT * FROM model m WHERE m.agency_code = :agencyCode AND m.user_id = s.model_id AND EXISTS (SELECT * FROM user um WHERE um.name = :castName AND um.id = m.user_id) ) AND s.job_id = j.id AND s.subscriber_status = 2 AND NOT (s.settlement_order_id IS NULL) ) OR EXISTS (SELECT * FROM offer o WHERE EXISTS (SELECT * FROM Model t WHERE t.agency_code = :agencyCode AND t.user_id = o.receiver_id AND EXISTS (SELECT * FROM User ut WHERE ut.name = :castName AND ut.id = t.user_id) ) AND o.job_id = j.id AND o.status = 10)",nativeQuery = true)
    List<Long> findJobIdByCastNameAndAgencyCode(@Param("agencyCode") String agencyCode,@Param("castName") String castName);

    /* organizerIdを持つキャストが起用された案件のIDを取得する */
    @Query(value = "SELECT id FROM job j WHERE EXISTS (SELECT * FROM subscriber s WHERE EXISTS (SELECT * FROM model m WHERE m.organizer_id = :organizerId AND m.user_id = s.model_id) AND s.job_id = j.id AND s.subscriber_status = 2 AND NOT (s.settlement_order_id IS NULL) ) OR EXISTS (SELECT * FROM offer o WHERE EXISTS (SELECT * FROM model t WHERE t.organizer_id = :organizerId AND t.user_id = o.receiver_id) AND o.job_id = j.id AND o.status = 10)",nativeQuery = true)
    List<Long> findJobIdByCastOrganizerId(@Param("organizerId") long organizerId);

    /* organizerIdを持つキャストが起用された案件のIDを取得し、かつキャスト名で案件を絞り込む */
    @Query(value = "SELECT id FROM job j WHERE EXISTS (SELECT * FROM subscriber s WHERE EXISTS (SELECT * FROM model m WHERE m.organizer_id = :organizerId AND m.user_id = s.model_id AND EXISTS (SELECT * FROM user um WHERE um.name = :castName AND um.id = m.user_id) ) AND s.job_id = j.id AND s.subscriber_status = 2 AND NOT (s.settlement_order_id IS NULL) ) OR EXISTS (SELECT * FROM offer o WHERE EXISTS (SELECT * FROM Model t WHERE t.organizer_id = :organizerId AND t.user_id = o.receiver_id AND EXISTS (SELECT * FROM User ut WHERE ut.name = :castName AND ut.id = t.user_id) ) AND o.job_id = j.id AND o.status = 10)",nativeQuery = true)
    List<Long> findJobIdByCastNameAndOrganizerId(@Param("organizerId") long organizerId,@Param("castName") String castName);

    /* 管理者用指定キャストを含む応募案件IDを取得 */
    @Query(value = "SELECT id FROM job j WHERE EXISTS (SELECT 1 FROM subscriber s WHERE EXISTS (SELECT 1 FROM user u WHERE u.name LIKE %:castName% AND u.id=s.model_id) AND s.job_id=j.id) GROUP BY j.id ",nativeQuery = true)
    List<Long> findJobIdJoinSubscriber(@Param("castName") String castName);

    /* 管理者用指定キャストを含む指名案件IDを取得 */
    @Query(value = "SELECT id FROM job j WHERE EXISTS (SELECT 1 FROM offer o WHERE EXISTS (SELECT 1 FROM user u WHERE u.name LIKE %:castName% AND u.id=o.receiver_id) AND o.job_id=j.id) GROUP BY j.id ",nativeQuery = true)
    List<Long> findJobIdJoinOffer(@Param("castName") String castName);

    @Query("SELECT COUNT(j) FROM Job j WHERE j.client.agency.id = :agencyId AND j.jobType = 0 AND DATE_FORMAT(j.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m') AND j.approvalStatus >= 1 ")
    Long countMonthlyClientRegistrationJob(@Param("agencyId") long agencyId);

    @Query("SELECT COUNT(j) FROM Job j WHERE j.client.agency.id = :agencyId AND j.jobType = 1 AND DATE_FORMAT(j.registerDatetime, '%Y%m') = DATE_FORMAT(NOW(), '%Y%m') AND j.approvalStatus >= 1 ")
    Long countMonthlyClientRegistrationOffer(@Param("agencyId") long agencyId);
    
    /*全クライアントの登録された累積募集案件数*/
    @Query(value = "SELECT IFNULL(COUNT(j.id), 0) as count FROM job j INNER JOIN user u ON u.id = j.client_id WHERE j.job_type=0 AND j.approval_status >= 2 AND u.user_status=1 "
            ,nativeQuery = true)
    int sumAllApplicationCount();
    
    /*指定アライアンスに属する全クライアントの登録された累積募集案件数*/
    @Query(value = "SELECT COUNT(j.id) FROM job j INNER JOIN user u ON u.id = j.client_id WHERE j.job_type=0 AND j.approval_status >= 2 AND u.alliance_id = :allianceId AND u.user_status=1 "
            ,nativeQuery = true)
    Integer sumAllAllianceApplicationCount(@Param("allianceId") long allianceId);
    
    /*全クライアントの登録された今月の募集案件数*/
    @Query(value = "SELECT IFNULL(SUM((SELECT COUNT(j.id) FROM job j WHERE j.job_type=0 AND j.approval_status >= 1 AND DATE_FORMAT(j.register_datetime, '%Y%m') = :date AND j.client_id = c.user_id )), 0) FROM client c LEFT JOIN user u ON c.user_id=u.id WHERE u.user_status=1 ",nativeQuery = true)
    int sumSearchMonthlyApplicationCount(@Param("date") String dateNum);
    
    /*一押し設定を初期化*/
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE job j SET j.recommend_level=0 WHERE j.recommend_level=2 ", nativeQuery = true)
    void initBestRecommend();

    /*クライアントIDを更新する*/
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE job j SET j.client_id =:clientId WHERE j.id =:id", nativeQuery = true)
    void updateClientIdById(@Param("clientId") long clientId, @Param("id") long id);
    
    /*もっとも古いおすすめ案件設定を初期化*/
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE job j SET j.recommend_level=0 WHERE j.id IN ( SELECT id FROM  (SELECT j.id FROM job j WHERE j.recommend_level = 1 ORDER BY j.recommend_register_datetime ASC LIMIT 1) as tmp ) ", nativeQuery = true)
    void initOldestRecommends();
    
    /*おすすめ案件の数を取得*/
    @Query(value = "SELECT COUNT(j.id) FROM job j WHERE j.recommend_level = 1 ", nativeQuery = true)
    Integer countRecommends();
    
    /* 一押し案件の取得 */
    @Query("SELECT j FROM Job j WHERE j.approvalStatus = 2 AND j.recommendLevel = 2 AND j.recruitmentStartDatetime <= now() AND j.recruitmentEndDatetime >= now() ORDER BY j.id DESC ")
    Job findOnePressJob();

    /* おすすめ案件の取得 */
    @Query("SELECT j FROM Job j WHERE j.approvalStatus = 2 AND j.recommendLevel = 1 AND j.recruitmentStartDatetime <= now() AND j.recruitmentEndDatetime >= now() ORDER BY j.id DESC ")
    List<Job> findRecommendJob();
    
    @Query("SELECT j FROM Job j WHERE j.approvalStatus = 2 AND j.id IN :jobIdList ")
    Page<Job> findByJobIds(@Param("jobIdList") List<Long> jobIdList, Pageable pageRequest);
    
    /* idとtokenでjobの件数を取得する。使用用途は主に存在チェック */
    @Query(value = "SELECT COUNT(j.id) FROM job j WHERE j.id = :jobId and j.job_token = :token", nativeQuery = true)
    int countJobByIdAndToken(@Param("jobId") long jobId, @Param("token") String token);

    /* job 「すべて」の件数取得 */
    @Query(value = "SELECT COUNT(*) FROM job WHERE delete_flg = 0 AND client_id = :clientId", nativeQuery = true)
    Integer countAll(@Param("clientId") long clientId);

    /* job 「審査」の件数取得 */
    @Query(value = "SELECT COUNT(*) FROM job WHERE delete_flg = 0 AND client_id = :clientId AND (approval_status = 1 OR approval_status = 3)", nativeQuery = true)
    Integer countExamination(@Param("clientId") long clientId);

    /* job 「掲載中」の件数取得 */
    @Query(value = "SELECT COUNT(*) FROM job WHERE delete_flg = 0 AND client_id = :clientId AND approval_status = 2 AND recruitment_start_datetime <= now() AND recruitment_end_datetime >= now()", nativeQuery = true)
    Integer countWanted(@Param("clientId") long clientId);

    /* job 「掲載終了」の件数取得 */
    @Query(value = "SELECT COUNT(*) FROM job WHERE delete_flg = 0 AND client_id = :clientId AND approval_status = 2 AND recruitment_end_datetime < now() AND work_end_datetime >= now()", nativeQuery = true)
    Integer countPostExit(@Param("clientId") long clientId);

    /* job 「終了」の件数取得 */
    @Query(value = "SELECT COUNT(*) FROM job WHERE delete_flg = 0 AND client_id = :clientId AND approval_status = 2 AND work_end_datetime < now()", nativeQuery = true)
    Integer countEnd(@Param("clientId") long clientId);

    /* 新着案件を5件取得(agencyCodeなし) */
    @Query(value="SELECT * FROM job WHERE job_type = 0 AND approval_status = 2 AND recruitment_start_datetime <= now() AND recruitment_end_datetime >= now() AND (set_limit = 0 OR set_limit = 1) ORDER BY recruitment_start_datetime DESC LIMIT 5", nativeQuery = true)
    List<Job> getNewArrivalJobs();

    /* 新着案件を5件取得(agencyCodeあり) */
    @Query(value="SELECT * FROM job WHERE job_type = 0 AND approval_status = 2 AND recruitment_start_datetime <= now() AND recruitment_end_datetime >= now() AND (set_limit = 0 OR (set_limit = 2 AND show_agencies LIKE %:agencyCode% )) ORDER BY recruitment_start_datetime DESC LIMIT 5", nativeQuery = true)
    List<Job> getNewArrivalJobsByAgencyCode(@Param("agencyCode") String agencyCode);

    /* 特定clientの新着案件を5件取得 */
    @Query(value="SELECT * FROM job WHERE client_id = :clientId AND job_type = 0 AND approval_status = 2 AND recruitment_start_datetime <= now() AND recruitment_end_datetime >= now() ORDER BY recruitment_start_datetime DESC LIMIT 5", nativeQuery = true)
    List<Job> getNewArrivalJobsByClient(@Param("clientId") long clientId);

    /* 一般公開してもよい新着案件を4件取得 */
    @Query(value="SELECT * FROM job WHERE job_type = 0 AND approval_status = 2 AND recruitment_start_datetime <= now() AND recruitment_end_datetime >= now() AND set_limit = 0 ORDER BY recruitment_start_datetime DESC LIMIT 4", nativeQuery = true)
    List<Job> getNewArrivalJobsByPublic();

    /* 削除対象データ件数取得 */
    @Query(value="SELECT count(id) FROM job WHERE approval_status = 0 AND register_datetime < DATE_FORMAT(now() - interval 90 day,'%Y%m%d')", nativeQuery=true)
    Integer countPastJob();
    
    /* 指名されたオファー ステータス検索 */
    @Query(value="SELECT j.id FROM job j INNER JOIN offer o on o.job_id = j.id INNER JOIN client c on c.user_id = j.client_id INNER JOIN agency a on a.id = c.agency_id WHERE j.job_type = 1 AND a.id =  :agentId AND o.status = :offerStatus", nativeQuery=true)
    List<Long> getOfferNominicationJobListByStatus(@Param("agentId") long agentId, @Param("offerStatus") Byte offerStatus);
    
    /* 削除対象JOBを削除 */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM job WHERE approval_status=0 AND register_datetime < DATE_FORMAT(now() - interval 90 day,'%Y%m%d')", nativeQuery=true)
    void deletePastJob();

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE job j SET j.recruitment_start_datetime = :recruitment_start_datetime WHERE j.id IN (SELECT o.job_id FROM offer o WHERE o.id = :offer_id)", nativeQuery = true)
    void updateRecruitmentStartDateTimeByOfferId(@Param("recruitment_start_datetime") Date recruitmentStartDateTime, @Param("offer_id") long offerId);

    @Query(value = "SELECT j.client_id FROM job j WHERE j.id = :jobId", nativeQuery = true)
    Long findClientIdByJobId(@Param("jobId") long jobId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE job j SET j.pass_level = :discountNumber WHERE j.id = :jobId", nativeQuery = true)
    void updatePassLevelByJobId(@Param("discountNumber") Short discountNumber, @Param("jobId") Long jobId);

    @Query(value = "select (jnum.num + onum.num) from (SELECT count(1) as num FROM subscriber s join job j on j.id = s.job_id WHERE s.model_id = :userId AND  s.subscriber_status IN (0, 3)) as jnum\n" +
            " join (select count(1) as num from job j join offer o on o.job_id = j.id where o.receiver_id = :userId and o.status IN (0, 6, 7, 8, 9)) as onum", nativeQuery = true)
    int countDoingJobForCast(@Param("userId") Long userId);

    @Query(value = "select jnum.num + onum.num  from (SELECT count(distinct (s.id)) as num FROM subscriber s join report r on r.subscriber_id = s.id WHERE s.model_id = :userId and s.subscriber_status = 2) as jnum join ( select count(distinct (o.id)) as num from offer o join report r on r.offer_id = o.id where o.receiver_id = :userId and o.status = 10) as onum", nativeQuery = true)
    int countReportFinishForCast(@Param("userId") Long userId);

    @Query(value = "select jnum.num + onum.num as jobnum from ( SELECT count(1) as num FROM subscriber s join job j on j.id = s.job_id WHERE s.model_id = :userId AND s.subscriber_status = 2) as jnum join ( select count(1) as num from job j join offer o on o.job_id = j.id where o.receiver_id = :userId and o.status = 10) as onum", nativeQuery = true)
    Integer countOfferPassedInThePast(@Param("userId") Long userId);

    @Query(value = "select job_id from subscriber where profile_code LIKE %:profileCode% ",nativeQuery = true)
    List<Long> findJobIdJoinSubscriberByProfileCode(@Param("profileCode") String profileCode);

    @Query(value = "select o.job_id from offer o  join model m on o.receiver_id = m.user_id where profile_code LIKE %:profileCode% ",nativeQuery = true)
    List<Long> findJobIdJoinOfferByProfileCode(@Param("profileCode") String profileCode);

    @Query(value = "select jobType from Job where id = :jobId")
    byte getJobtype(long jobId);

    boolean existsByIdAndDeleteFlg(Long jobId, byte deleteFlg);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE job j SET j.service_cast_fee = :serviceCastFee WHERE j.id = :jobId", nativeQuery = true)
    void updateCastServiceFeeByJobId(@Param("jobId") Long jobId, @Param("serviceCastFee") float serviceCastFee);

	Optional<Job> findById(Long id);

    @Query(value = "select serviceCastFee from Job where id = :jobId")
    Float getServiceCastFeeById(Long jobId);
}
