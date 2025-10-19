package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobForCsv;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * service テーブルリポジトリ
 */
public interface JobForCsvRepository extends JpaRepository<JobForCsv, Long>, JpaSpecificationExecutor<JobForCsv> {

	//HBLab 20210121 add j.offer_type to query
	// 21052024 add job status = 0 to exported list
	@Query(value="select c.user_id as client_id, c.agency_code, c.usage_corporate_abbreviation, c.corporate_abbreviation, o.sns_usage, o.sns_post_count, u.name as company_name, u.alliance_indification_code, u.type_id as client_type_id, j.id, j.job_token, j.job_type, j.job_name, j.approval_status, j.client_name, j.url, o.image_usage_start, o.image_usage_end, o.image_usage_no_limit, o.accepts_suggestions, o.contention_start, o.contention_end, o.information_place, j.applicant_count, j.appearance_fee, j.work_start_datetime, j.work_end_datetime, j.recruitment_age_min, j.recruitment_age_max, j.recruitment_start_datetime, j.recruitment_end_datetime, j.selection_announcement, j.img1_caption, j.img2_caption, j.img3_caption,j.movie_caption, j.free_question1, j.free_question2, j.free_question3, j.free_question4, j.free_question5, j.register_datetime, s.settlement_order_date, j.open_flag, j.genre, j.set_limit, j.show_agencies, j.offer_type, alli.subdomain, cs.payment_type as client_payment_type, CASE WHEN passed_count IS NULL THEN 0 ELSE passed_count END as passed_count, CASE WHEN under_review_count IS NULL THEN 0 ELSE under_review_count END as under_review_count, CASE WHEN failure_count IS NULL THEN 0 ELSE failure_count END as failure_count, CASE WHEN undetermined_count IS NULL THEN 0 ELSE undetermined_count END as undetermined_count from job j inner join client c on j.client_id = c.user_id inner join user u on j.client_id = u.id left join alliance alli on u.alliance_id = alli.id left join client_settlement cs on c.user_id = cs.client_id left join offer_item o on j.id = o.job_id left join (select job_id, max(transaction_datetime) as settlement_order_date from settlement_order group by job_id) s on j.id = s.job_id left join (select job_id, count(*) as passed_count from subscriber where subscriber_status = 2 group by job_id) passed on j.id = passed.job_id left join (select job_id, count(*) as under_review_count from subscriber where subscriber_status = 3 group by job_id) under_review on j.id = under_review.job_id left join (select job_id, count(*) as failure_count from subscriber where subscriber_status = 4 group by job_id) failure on j.id = failure.job_id left join (select job_id, count(*) as undetermined_count from subscriber where subscriber_status = 0 group by job_id) undetermined on j.id = undetermined.job_id WHERE j.job_type = 0 ", nativeQuery = true)
	List<JobForCsv> findForCsv();
}