package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ReportForAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportForAdminRepository extends JpaRepository<ReportForAdmin, Long>, JpaSpecificationExecutor<ReportForAdmin> {
	
	//募集案件の評価csv
	@Query(value = "SELECT * FROM ( (SELECT r.id, r.subscriber_id, r.offer_id, r.status, r.review, r.operated_datetime, r.evaluation, r.reporter_type, r.version, r.register_datetime, r.violation_type, r.violation_detail, j.id AS job_id, j.job_type, j.job_name, cl.id AS client_id, cl.name AS client_name, ca.id AS cast_id, m.profile_code, ca.name AS cast_name, cl.type_id AS client_type_id FROM report r INNER JOIN subscriber s ON s.id = r.subscriber_id INNER JOIN job j ON j.id = s.job_id INNER JOIN model m ON m.profile_code = s.profile_code INNER JOIN user ca ON m.user_id = ca.id INNER JOIN user cl ON j.client_id = cl.id WHERE r.reporter_type = 2) UNION (SELECT r.id, r.subscriber_id, r.offer_id, r.status, r.review, r.operated_datetime, r.evaluation, r.reporter_type, r.version, r.register_datetime, r.violation_type, r.violation_detail, j.id AS job_id, j.job_type, j.job_name, cl.id AS client_id, cl.name AS client_name, ca.id AS cast_id, m.profile_code, ca.name AS cast_name, cl.type_id AS client_type_id FROM report r INNER JOIN offer o ON o.id = r.offer_id INNER JOIN job j ON j.id = o.job_id INNER JOIN model m ON m.user_id = o.receiver_id INNER JOIN user ca ON m.user_id = ca.id INNER JOIN user cl ON j.client_id = cl.id WHERE r.reporter_type = 2) ) AS ui ORDER BY ui.id", nativeQuery = true)
	List<ReportForAdmin> findForCsv();

}
