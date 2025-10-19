package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.RegularCsvJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 *
 */
public interface RegularCsvForJobRepository extends JpaRepository<RegularCsvJob, Long>, JpaSpecificationExecutor<RegularCsvJob> {

	// 有効なキャストジャンルのリストを取得する
	@Query(value = "SELECT " +
			" cs.payment_type as client_payment_type," +
			" al.subdomain AS alliance_subdomain," +
			" j.id, " +
			" j.register_datetime, " +
			//CONCAT('"', replace(replace(replace(j.job_name, '\r\n', ' '), '\r', ' '), '\n', ' '), '"') as job_name,
			" j.job_name, " +
			" c.user_id AS client_id, " +
			//CONCAT('"', j.client_name, '"') as client_name,
			" j.client_name, " +
			" c.agency_code, " +
			" j.approval_status, " +
			" j.applicant_count, " +
			" j.appearance_fee, " +
			" j.recruitment_start_datetime, " +
			" j.recruitment_end_datetime, " +
			" j.work_start_datetime, " +
			" j.work_end_datetime, " +
			" s.settlement_order_date, " +
			" CASE WHEN passed_count IS NULL THEN 0 ELSE passed_count END as passed_count, " +
			" CASE WHEN under_review_count IS NULL THEN 0 ELSE under_review_count END as under_review_count, " +
			" CASE WHEN failure_count IS NULL THEN 0 ELSE failure_count END as failure_count, " +
			" CASE WHEN undetermined_count IS NULL THEN 0 ELSE undetermined_count END as undetermined_count " +
			" FROM job j " +
			" INNER JOIN client c ON j.client_id = c.user_id " +
			" INNER JOIN user u ON j.client_id = u.id " +
			" LEFT JOIN offer_item o ON j.id = o.job_id " +
			" LEFT JOIN (select job_id, max(transaction_datetime) AS settlement_order_date FROM settlement_order GROUP BY job_id) s ON j.id = s.job_id " +
			" LEFT JOIN (select job_id, count(*) AS passed_count FROM subscriber WHERE subscriber_status = 2 GROUP BY job_id) passed ON j.id = passed.job_id " +
			" LEFT JOIN (select job_id, count(*) AS under_review_count FROM subscriber WHERE subscriber_status = 3 GROUP BY job_id) under_review ON j.id = under_review.job_id " +
			" LEFT JOIN (select job_id, count(*) AS failure_count FROM subscriber WHERE subscriber_status = 4 GROUP BY job_id) failure ON j.id = failure.job_id " +
			" LEFT JOIN (select job_id, count(*) AS undetermined_count FROM subscriber WHERE subscriber_status = 0 GROUP BY job_id) undetermined ON j.id = undetermined.job_id " +
			" LEFT JOIN client_settlement cs on c.user_id = cs.client_id " +
			" LEFT JOIN  alliance al ON u.alliance_id = al.id " +
			" WHERE j.job_type = 0 AND j.approval_status >= 0 " +
			" AND j.register_datetime >= :start " +
			" AND j.register_datetime <= :end " +
			" ORDER BY j.register_datetime ASC "
			, nativeQuery = true)
	List<RegularCsvJob> getRegularCsvJob(@Param("start") String start, @Param("end") String end);

}
