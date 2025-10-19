package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastUseCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Created by k-kato on 2017/06/21.
 */
public interface CastUseCountRepository extends JpaRepository<CastUseCount, Long>, JpaSpecificationExecutor<CastUseCount> {
	
	@Query(value = "SELECT SUM(c.application_count), SUM(c.designation_count), "
			+ "SUM(c.application_establishment_count) + SUM(c.designation_establishment_count), "
			+ "SUM(monthly_application_establishment_count) + SUM(monthly_designation_establishment_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE m.agency_code=:agencyCode "
			,nativeQuery = true)
	List<Long> countCastData(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(c.application_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE m.agency_code=:agencyCode "
			,nativeQuery = true)
	Integer sumApplicationCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(c.designation_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE m.agency_code=:agencyCode "
			,nativeQuery = true)
	Integer sumDesignationCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(c.application_establishment_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE m.agency_code=:agencyCode "
			,nativeQuery = true)
	Integer sumApplicationEstablishmentCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(c.designation_establishment_count)"
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE m.agency_code=:agencyCode "
			,nativeQuery = true)
	Integer sumDesignationEstablishmentCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(c.monthly_application_establishment_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE m.agency_code=:agencyCode "
			,nativeQuery = true)
	Integer sumMonthlyApplicationEstablishmentCount(@Param("agencyCode") String agencyCode);

	@Query(value = "SELECT SUM(c.monthly_designation_establishment_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE m.agency_code=:agencyCode "
			,nativeQuery = true)
	Integer sumMonthlyDesignationEstablishmentCount(@Param("agencyCode") String agencyCode);
	
	/*全キャストの当月までの累計応募回数*/
	@Query(value = "SELECT SUM(c.application_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			,nativeQuery = true)
	Integer sumAllApplicationCount();
	
	/*全キャストの当月までの累計応募者数*/
	@Query(value = "SELECT COUNT(*) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE c.application_count > 0 "
			,nativeQuery = true)
	Integer sumAllApplicationCastCount();
	
	/*全キャストの当月までの累計指名された回数*/
	@Query(value = "SELECT SUM(c.designation_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			,nativeQuery = true)
	Integer sumAllDesignationCount();
	
	/*全キャストの当月までの累計指名された人数*/
	@Query(value = "SELECT COUNT(*) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE c.designation_count > 0 "
			,nativeQuery = true)
	Integer sumAllDesignationCastCount();
	
	/*当月のキャスト全応募回数*/
	@Query(value = "SELECT SUM(c.monthly_application_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			,nativeQuery = true)
	Integer sumAllMonthlyApplicationCount();
	
	/*当月のキャスト全応募者数*/
	@Query(value = "SELECT COUNT(*) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE c.monthly_application_count > 0 "
			,nativeQuery = true)
	Integer sumAllMonthlyApplicationCastCount();
	
	/*当月の全指名された回数*/
	@Query(value = "SELECT SUM(c.monthly_designation_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			,nativeQuery = true)
	Integer sumAllMonthlyDesignationCount();
	
	/*当月の全指名された人数*/
	@Query(value = "SELECT COUNT(*) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			+ "WHERE c.monthly_designation_count > 0 "
			,nativeQuery = true)
	Integer sumAllMonthlyDesignationCastCount();
	
	/*当月の全応募起用確定数*/
	@Query(value = "SELECT SUM(c.monthly_application_establishment_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			,nativeQuery = true)
	Integer sumMonthlyApplicationEstablishmentCount();

	/*当月の全指名確定数*/
	@Query(value = "SELECT SUM(c.monthly_designation_establishment_count) "
			+ "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id "
			,nativeQuery = true)
	Integer sumMonthlyDesignationEstablishmentCount();
	
	   /*募集の稼働予定者数*/
    @Query(value = "SELECT COUNT(*) "
            + "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id WHERE c.monthly_application_establishment_count > 0 "
            ,nativeQuery = true)
    Integer sumMonthlyApplicationEstablishmentCastCount();

    /*指名の稼働予定者数*/
    @Query(value = "SELECT COUNT(*) "
            + "FROM cast_use_count c LEFT JOIN model m ON c.model_id=m.user_id WHERE c.monthly_designation_establishment_count > 0 "
            ,nativeQuery = true)
    Integer sumMonthlyDesignationEstablishmentCastCount();
	
}
