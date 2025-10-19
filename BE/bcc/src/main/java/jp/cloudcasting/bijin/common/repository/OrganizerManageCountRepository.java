package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OrganizerManageCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Created by k-kato on 2017/06/26.
 */
public interface OrganizerManageCountRepository extends JpaRepository<OrganizerManageCount, Long>, JpaSpecificationExecutor<OrganizerManageCount> {
    @Query("SELECT o FROM OrganizerManageCount o WHERE o.organizerId = :organizerId")
    Optional<OrganizerManageCount> findOneManageCount(@Param("organizerId")long organizerId);

	@Query(value = "SELECT SUM(o.casts_application_count) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.agency_id=:organizerId "
			,nativeQuery = true)
	Integer sumApplicationCount(@Param("organizerId") Long organizerId);

	@Query(value = "SELECT SUM(o.casts_designation_count) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.agency_id=:organizerId "
			,nativeQuery = true)
	Integer sumDesignationCount(@Param("organizerId") Long organizerId);

	@Query(value = "SELECT SUM(o.casts_application_establishment_count) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.agency_id=:organizerId "
			,nativeQuery = true)
	Integer sumApplicationEstablishmentCount(@Param("organizerId") Long organizerId);

	@Query(value = "SELECT SUM(o.casts_designation_establishment_count) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.agency_id=:organizerId "
			,nativeQuery = true)
	Integer sumDesignationEstablishmentCount(@Param("organizerId") Long organizerId);
	
	@Query(value = "SELECT IFNULL(SUM(o.casts_monthly_application_count),0) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.agency_id=:organizerId "
			,nativeQuery = true)
	Integer sumMonthlyApplicationCount(@Param("organizerId") Long organizerId);

	@Query(value = "SELECT IFNULL(SUM(o.casts_monthly_designation_count),0) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.agency_id=:organizerId "
			,nativeQuery = true)
	Integer sumMonthlyDesignationCount(@Param("organizerId") Long organizerId);

	@Query(value = "SELECT IFNULL(SUM(o.casts_monthly_application_establishment_count),0) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.user_id=:organizerId "
			,nativeQuery = true)
	Integer sumMonthlyApplicationEstablishmentCount(@Param("organizerId") Long organizerId);

	@Query(value = "SELECT IFNULL(SUM('o.casts_monthly_designation_establishment_count'),0) "
			+ "FROM organizer_manage_count o LEFT JOIN client cl ON o.organizer_id=cl.user_id "
			+ "WHERE cl.agency_id=:organizerId "
			,nativeQuery = true)
	Integer sumMonthlyDesignationEstablishmentCount(@Param("organizerId") Long organizerId);
    
}
