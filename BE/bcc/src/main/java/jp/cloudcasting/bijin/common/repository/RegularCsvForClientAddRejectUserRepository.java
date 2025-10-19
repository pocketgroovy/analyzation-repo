package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.RegularCsvClientAddRejectUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 *
 */
public interface RegularCsvForClientAddRejectUserRepository extends JpaRepository<RegularCsvClientAddRejectUser, Long>, JpaSpecificationExecutor<RegularCsvClientAddRejectUser> {

	// 有効なキャストジャンルのリストを取得する
	@Query(value = "SELECT " +
			" c.user_id, " +
			" u.created, " +
			" c.newsletter_receipt_flg, " +
			" cs.payment_type as client_payment_type," +
			" al.subdomain AS alliance_subdomain," +
			" c.corporate_abbreviation as corporate_abbreviation, " +
			" u.name, " +
			" a.code code, " +
			" c.prefecture_id, " +
			" u.last_login last_login, " +
			" CASE WHEN cc.recruitment_count IS NULL THEN 0 ELSE cc.recruitment_count END AS recruitment_count, " +
			" CASE WHEN sc.approved_job_count IS NULL THEN 0 ELSE sc.approved_job_count END AS approved_job_count, " +
			" CASE WHEN cc.recruitment_establishment_count IS NULL THEN 0 ELSE cc.recruitment_establishment_count END AS recruitment_establishment_count, " +
			" CASE WHEN cc.designation_count IS NULL THEN 0 ELSE cc.designation_count END AS designation_count, " +
			" CASE WHEN oc.approved_offer_count IS NULL THEN 0 ELSE oc.approved_offer_count END AS approved_offer_count, " +
			" CASE WHEN cc.designation_establishment_count IS NULL THEN 0 ELSE cc.designation_establishment_count END AS designation_establishment_count, " +
			" u.user_status " +
			" FROM client c " +
			" INNER JOIN user u ON c.user_id = u.id " +
			" LEFT JOIN agency a ON c.agency_id = a.id " +
			" LEFT JOIN client_use_count cc on c.user_id = cc.client_id " +
			" LEFT JOIN (select client_id, count(*) as approved_job_count from job where approval_status = 2 AND job_type = 0 group by client_id) sc ON c.user_id = sc.client_id " +
			" LEFT JOIN (select client_id, count(*) as approved_offer_count from job where approval_status = 2 AND job_type = 1 group by client_id) oc ON c.user_id = oc.client_id " +
			" LEFT JOIN client_settlement cs on c.user_id = cs.client_id " +
			" LEFT JOIN  alliance al ON u.alliance_id = al.id " +
			" WHERE u.created >= :start " +
			" AND u.type_id = 1 " +
			" AND u.created <= :end " +
			" ORDER BY u.created ASC "
			, nativeQuery = true)
	List<RegularCsvClientAddRejectUser> getRegularCsvClient(@Param("start") String start, @Param("end") String end);

}
