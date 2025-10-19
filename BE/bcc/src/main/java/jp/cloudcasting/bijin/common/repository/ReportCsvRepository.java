package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ReportCsv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReportCsvRepository  extends JpaRepository<ReportCsv, Long>, JpaSpecificationExecutor<ReportCsv> {
	
	//募集案件の評価csv
	@Query(value = "select r.id, s.profile_code profile_code, r.evaluation evaluation from report r "
			+ "inner join subscriber s on r.subscriber_id = s.id "
			+ "inner join model m on s.model_id = m.user_id "
			+ "where r.reporter_type=1 and s.settlement_order_id is not null and r.operated_datetime is NULL",nativeQuery = true)
	List<ReportCsv> findByEvaluationSubscriber();

	//指名案件の評価csv
	@Query(value = "select r.id, m.profile_code profile_code, r.evaluation evaluation from report r "
            + "inner join offer o on r.offer_id = o.id "
            + "inner join model m on o.receiver_id = m.user_id "
            + "where r.reporter_type=1 and o.settlement_order_id is not null and r.operated_datetime is NULL",nativeQuery = true)
	List<ReportCsv> findByEvaluationOffer();
}
