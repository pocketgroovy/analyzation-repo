package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferManagementCsv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * offer テーブルリポジトリ
 */
public interface OfferManagementCsvRepository extends JpaRepository<OfferManagementCsv, Long>, JpaSpecificationExecutor<OfferManagementCsv> {

	/* 指名案件管理(CSV出力用) */
	@Query(value="select o.id, j.id job_id, c.user_id client_id, 1000000+c.user_id cal_client_id, a.code agency_code, u.name, u.type_id, j.job_type, j.job_name, o.status, j.client_name, m.profile_code, j.url, "
			+ "oi.image_usage_start, oi.image_usage_end, oi.image_usage_no_limit, oi.accepts_suggestions, oi.contention_start, oi.contention_end, "
			+ "oi.information_place, j.applicant_count, j.appearance_fee, j.work_start_datetime, j.work_end_datetime, j.recruitment_start_datetime, "
			/* HBLab 20210121 add j.offer_type to query */
			+ "j.recruitment_end_datetime, j.selection_announcement, j.register_datetime, so.transaction_datetime, o.work_end_datetime definition_work_end_datetime, o.remarks, j.genre, j.offer_type, alli.subdomain, cs.payment_type as client_payment_type, "
			+ "u.alliance_indification_code " +
			", c.usage_corporate_abbreviation " +
			"    , c.corporate_abbreviation " +
			"    , oi.sns_usage " +
			"    , oi.sns_post_count " +
			"    , un.name as cast_name  " +
			"    , m.agency_code as agency_code_cast " +
			"    , op.operation_start_datetime as operation_start_datetime " +
			"    , op.operation_end_datetime as operation_end_datetime "
			+ "from offer o inner join model m on o.receiver_id=m.user_id "
			+ "inner join job j on o.job_id=j.id "
			+ "inner join client c on j.client_id=c.user_id "
			+ "inner join user u on c.user_id=u.id "
			+ "left join alliance alli on u.alliance_id=alli.id "
			+ "left join client_settlement cs on c.user_id=cs.client_id "
			+ "left join agency a on c.agency_id=a.id "
			+ "left join settlement_order so on o.settlement_order_id=so.order_id "
			+ "left join offer_item oi on o.job_id=oi.job_id " +
			" left join (select us.name, us.id from user us) as un  on un.id = o.receiver_id " +
			" left join operation_detail op on (op.job_id = o.job_id and op.cast_id = o.receiver_id) " +
			"where o.status>=0 LIMIT 200 OFFSET :startPosition", nativeQuery = true)
	List<OfferManagementCsv> findByOfferManagementCsv(@Param("startPosition") int startPosition);

	@Query(value="select count(*) from offer where status>=0", nativeQuery = true)
	Integer numOfferManagementCsv();

}
