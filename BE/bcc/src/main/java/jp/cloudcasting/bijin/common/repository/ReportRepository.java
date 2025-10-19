package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Created by k-kato on 2017/02/08.
 */
public interface ReportRepository  extends JpaRepository<Report, Long>, JpaSpecificationExecutor<Report> {
	
	//JobIDからレポートを取得
	@Query("SELECT r FROM Report r WHERE EXISTS (SELECT s FROM Subscriber s WHERE s.job.id = :jobid AND s.id = r.subscriber.id) OR EXISTS (SELECT o FROM Offer o WHERE o.job.id = :jobid AND o.id = r.offer.id) ")
	Page<Report> findReportByJobId(Pageable pageRequest,@Param("jobid") long jobId);

	//JobIDとステータスからレポートを取得
	@Query("SELECT r FROM Report r WHERE r.status = :status AND EXISTS (SELECT s FROM Subscriber s WHERE s.job.id = :jobid AND s.id = r.subscriber.id) OR EXISTS (SELECT o FROM Offer o WHERE o.job.id = :jobid AND o.id = r.offer.id) ")
	Page<Report> findReportByStatusAndJobId(Pageable pageRequest,@Param("status") byte status,@Param("jobid") long jobId);

	//JobIDからレポート件数を取得
	@Query(value = "SELECT COUNT(*) FROM report WHERE (EXISTS (SELECT * FROM subscriber WHERE subscriber.job_id = :jobid AND subscriber.id = report.subscriber_id) OR EXISTS (SELECT * FROM offer WHERE offer.job_id = :jobid AND offer.id = report.offer_id)) ",nativeQuery = true)
	int numReportByJobId(@Param("jobid") long jobId);

	//JobIDとステータスからレポート件数を取得
	@Query(value = "SELECT COUNT(*) FROM report WHERE status = :status AND (EXISTS (SELECT * FROM subscriber WHERE subscriber.job_id = :jobid AND subscriber.id = report.subscriber_id) OR EXISTS (SELECT * FROM offer WHERE offer.job_id = :jobid AND offer.id = report.offer_id)) ",nativeQuery = true)
	int numReportByStatusAndJobId(@Param("status") byte status,@Param("jobid") long jobId);

	@Query("SELECT r FROM Report r WHERE r.subscriber.settlementOrderId = :settlementOrderId AND r.reporterType = 1 ")
	List<Report> findBySettlementOrderIdSubscriber(@Param("settlementOrderId") long settlementOrderId);

	@Query("SELECT r FROM Report r WHERE r.offer.settlementOrderId = :settlementOrderId AND r.reporterType = 1 ")
	List<Report> findBySettlementOrderIdOffer(@Param("settlementOrderId") long settlementOrderId);

	@Query("SELECT r FROM Report r WHERE r.subscriber.job.id = :jobId AND r.reporterType = 1 ")
	List<Report> findByJobIdSubscriber(@Param("jobId") long jobId);

	@Query("SELECT r FROM Report r WHERE r.offer.job.id = :jobId AND r.reporterType = 1 ")
	List<Report> findByJobIdOffer(@Param("jobId") long jobId);

	//レポートIDからレポートを取得
	@Query("SELECT r FROM Report r WHERE r.id = :reportid ")
	Report findReportByReportId(@Param("reportid") long reportId);
	
	//modelIDからclient認証済みの完了報告数を取得
	@Query(value = "SELECT COUNT(*) FROM report WHERE status=2 AND (EXISTS (SELECT * FROM subscriber WHERE subscriber.model_id = :modelid AND subscriber.id = report.subscriber_id) OR EXISTS (SELECT * FROM offer WHERE offer.receiver_id = :modelid AND offer.id = report.offer_id)) ",nativeQuery = true)
	Integer countAppointments(@Param("modelid") long modelId);	

	//modelIDからモデルの評価の平均を取得
	@Query(value = "SELECT AVG(evaluation) FROM report WHERE EXISTS (SELECT * FROM subscriber WHERE subscriber.model_id = :modelid AND subscriber.id = report.subscriber_id) OR EXISTS (SELECT * FROM offer WHERE offer.receiver_id = :modelid AND offer.id = report.offer_id) AND reporter_type = 1",nativeQuery = true)
	Byte countAverageEvaluation(@Param("modelid") long modelId);

	@Query("SELECT r FROM Report r WHERE (r.offer IS NOT NULL OR r.subscriber IS NOT NULL) AND r.reporterType = 2 ")
    List<Report> findCastReportList();

	@Query("SELECT r FROM Report r WHERE r.violationType IS NOT NULL ")
	List<Report> getAllViolationList();

	@Query("SELECT r FROM Report r WHERE r.offer.id = :offerId AND r.reporterType = 1")
    Optional<Report> findReportByOfferId(@Param("offerId") long offerId);

	@Query("SELECT r FROM Report r WHERE r.subscriber.id = :subscriberId AND r.reporterType = 1")
	Optional<Report> findReportBySubscriberId(@Param("subscriberId") long subscriberId);
	
	//JobIdから報告済みキャストレポートの中で最も古い登録日時を取得
    @Query(value = "SELECT r.register_datetime FROM report r LEFT JOIN subscriber s ON r.subscriber_id = s.id LEFT JOIN offer o ON r.offer_id = o.id where (s.job_id = :jobid OR o.job_id= :jobid)  AND r.reporter_type=2 ORDER BY r.register_datetime ASC LIMIT 1 ", nativeQuery = true)
    Date castRegisterDateByJobId(@Param("jobid") long jobid);
    
    //JobIdから報告済みクライアントレポートの中で最も古い登録日時を取得
    @Query(value = "SELECT r.register_datetime FROM report r LEFT JOIN subscriber s ON r.subscriber_id = s.id LEFT JOIN offer o ON r.offer_id = o.id where (s.job_id = :jobid OR o.job_id= :jobid)  AND r.reporter_type=1 ORDER BY r.register_datetime ASC LIMIT 1 ", nativeQuery = true)
    Date clientRegisterDateByJobId(@Param("jobid") long jobid);

	@Query(value="SELECT COUNT(*) FROM report r LEFT OUTER JOIN subscriber s ON s.id = r.subscriber_id WHERE s.job_id = :jobid AND r.reporter_type = 2 ", nativeQuery = true)
	int numReportSubscriberForJobId(@Param("jobid") long jobid);

	@Query(value="SELECT COUNT(*) FROM report r WHERE r.offer_id = :offerid AND r.reporter_type = 2 ", nativeQuery = true)
	int numReportOffer(@Param("offerid") long offerid);

}
