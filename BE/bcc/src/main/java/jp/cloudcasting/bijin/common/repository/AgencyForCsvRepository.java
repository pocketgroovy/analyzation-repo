package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AgencyForCsv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * agency テーブルリポジトリ
 */
public interface AgencyForCsvRepository extends JpaRepository<AgencyForCsv, Long>, JpaSpecificationExecutor<AgencyForCsv>  {

	@Query(value = "SELECT a.id, a.name, a.code, a.email, a.created, CASE WHEN client_count IS NULL THEN 0 ELSE client_count END as client_count, CASE WHEN cast_count IS NULL THEN 0 ELSE cast_count END as cast_count, CASE WHEN am.casts_application_count IS NULL THEN 0 ELSE am.casts_application_count END as casts_application_count, CASE WHEN am.casts_designation_count IS NULL THEN 0 ELSE am.casts_designation_count END as casts_designation_count, CASE WHEN am.casts_application_establishment_count IS NULL THEN 0 ELSE am.casts_application_establishment_count END + CASE WHEN am.casts_designation_establishment_count IS NULL THEN 0 ELSE am.casts_designation_establishment_count END as casts_establishment_offer_count, CASE WHEN am.casts_monthly_application_establishment_count IS NULL THEN 0 ELSE am.casts_monthly_application_establishment_count END + CASE WHEN am.casts_monthly_designation_establishment_count IS NULL THEN 0 ELSE am.casts_monthly_designation_establishment_count END as casts_monthly_establishment_offer_count, CASE WHEN am.clients_recruitment_count IS NULL THEN 0 ELSE am.clients_recruitment_count END as clients_recruitment_count, CASE WHEN am.clients_designation_count IS NULL THEN 0 ELSE am.clients_designation_count END as clients_designation_count, CASE WHEN am.clients_recruitment_establishment_count IS NULL THEN 0 ELSE am.clients_recruitment_establishment_count END + CASE WHEN am.clients_designation_establishment_count IS NULL THEN 0 ELSE am.clients_designation_establishment_count END as clients_establishment_offer_count, CASE WHEN am.clients_monthly_recruitment_establishment_count IS NULL THEN 0 ELSE am.clients_monthly_recruitment_establishment_count END + CASE WHEN am.clients_monthly_designation_establishment_count  IS NULL THEN 0 ELSE am.clients_monthly_designation_establishment_count END as clients_monthly_establishment_offer_count, a.authority_level FROM agency a left join agent_manage_count am on a.id = am.agency_id left join (select agency_id, count(*) as client_count from client group by agency_id) c on c.agency_id = a.id left join (select agency_code, count(*) as cast_count from model group by agency_code) m on m.agency_code = a.code WHERE a.delete_flag = 0", nativeQuery = true)
	List<AgencyForCsv> findActiveAgencies();
}
