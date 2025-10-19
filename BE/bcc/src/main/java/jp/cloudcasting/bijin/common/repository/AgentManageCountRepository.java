package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AgentManageCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Created by k-kato on 2017/06/26.
 */
public interface AgentManageCountRepository extends JpaRepository<AgentManageCount, Long>, JpaSpecificationExecutor<AgentManageCount> {

    @Query("SELECT a FROM AgentManageCount a WHERE a.agencyId = :agencyId")
    Optional<AgentManageCount> findOneManageCount(@Param("agencyId")long agencyId);
    
	@Query(value = "SELECT SUM(a.casts_application_count) "
			+ "FROM agent_manage_count a LEFT JOIN client cl ON a.agency_id=cl.user_id "
			+ "WHERE cl.agency_code LIKE :agencyCode "
			,nativeQuery = true)
	Integer sumApplicationCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(a.casts_designation_count) "
			+ "FROM agent_manage_count a LEFT JOIN client cl ON a.agency_id=cl.user_id "
			+ "WHERE cl.agency_code LIKE :agencyCode "
			,nativeQuery = true)
	Integer sumDesignationCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(a.casts_application_establishment_count) "
			+ "FROM agent_manage_count a LEFT JOIN client cl ON a.agency_id=cl.user_id "
			+ "WHERE cl.agency_code LIKE :agencyCode "
			,nativeQuery = true)
	Integer sumApplicationEstablishmentCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(a.casts_designation_establishment_count) "
			+ "FROM agent_manage_count a LEFT JOIN client cl ON a.agency_id=cl.user_id "
			+ "WHERE cl.agency_code LIKE:agencyCode "
			,nativeQuery = true)
	Integer sumDesignationEstablishmentCount(@Param("agencyCode") String agencyCode);
	
	@Query(value = "SELECT IFNULL(SUM(a.casts_monthly_application_count),0) "
			+ "FROM agent_manage_count a LEFT JOIN client cl ON a.agency_id=cl.user_id "
			+ "WHERE cl.agency_code LIKE :agencyCode "
			,nativeQuery = true)
	Integer sumMonthlyApplicationCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT IFNULL(SUM(a.casts_monthly_designation_count),0) "
			+ "FROM agent_manage_count a LEFT JOIN client cl ON a.agency_id=cl.user_id "
			+ "WHERE cl.agency_code LIKE :agencyCode "
			,nativeQuery = true)
	Integer sumMonthlyDesignationCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT IFNULL(SUM(a.casts_monthly_application_establishment_count),0) "
			+ "FROM agent_manage_count a LEFT JOIN agency ag ON a.agency_id=ag.id "
			+ "WHERE ag.code LIKE :agencyCode "
			,nativeQuery = true)
	Integer sumMonthlyApplicationEstablishmentCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT IFNULL(SUM(a.casts_monthly_designation_establishment_count),0) "
			+ "FROM agent_manage_count a LEFT JOIN client cl ON a.agency_id=cl.user_id "
			+ "WHERE cl.agency_code LIKE :agencyCode "
			,nativeQuery = true)
	Integer sumMonthlyDesignationEstablishmentCount(@Param("agencyCode") String agencyCode);
}
