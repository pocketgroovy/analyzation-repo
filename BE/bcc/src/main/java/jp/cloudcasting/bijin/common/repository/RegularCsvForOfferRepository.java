package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.RegularCsvOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 *
 */
public interface RegularCsvForOfferRepository extends JpaRepository<RegularCsvOffer, Long>, JpaSpecificationExecutor<RegularCsvOffer> {

	@Query(value = "SELECT " +
			" cs.payment_type as client_payment_type," +
			" al.subdomain AS alliance_subdomain," +
			" o.id, " +
			" o.register_datetime, " +
			" j.id AS job_id, " +
			//CONCAT('"', replace(replace(replace(j.job_name, '\r\n', ' '), '\r', ' '), '\n', ' '), '"') as job_name,
			" j.job_name, " +
			" j.client_id, " +
			//CONCAT('"', j.client_name, '"') as client_name,
			" j.client_name, " +
			" c.agency_code, " +
			" CASE WHEN j.approval_status > 0 THEN o.status ELSE 99 END AS status, " +
			" m.profile_code, " +
			" j.appearance_fee, " +
			" j.recruitment_start_datetime, " +
			" j.recruitment_end_datetime, " +
			" j.work_start_datetime, " +
			" j.work_end_datetime, " +
			" s.settlement_order_date " +
			" FROM offer o " +
			" INNER JOIN job j ON o.job_id = j.id " +
			" INNER JOIN model m ON o.receiver_id = m.user_id " +
			" INNER JOIN client c ON o.submitter_id = c.user_id " +
			" LEFT JOIN (select job_id, max(transaction_datetime) AS settlement_order_date FROM settlement_order GROUP BY job_id) s ON o.job_id = s.job_id " +
			" INNER JOIN user u ON j.client_id = u.id " +
			" LEFT JOIN client_settlement cs on c.user_id = cs.client_id " +
			" LEFT JOIN  alliance al ON u.alliance_id = al.id " +
			" WHERE o.register_datetime >= :start " +
			" AND o.register_datetime <= :end " +
			/*Hblab 20210113 start : Add new conditions exclude offer draft */
			" AND j.approval_status >= 0 " +
			/*Hblab 20210113 end*/
			" ORDER BY o.register_datetime ASC "
			, nativeQuery = true)
	List<RegularCsvOffer> getRegularCsvOffer(@Param("start") String start, @Param("end") String end);

}
