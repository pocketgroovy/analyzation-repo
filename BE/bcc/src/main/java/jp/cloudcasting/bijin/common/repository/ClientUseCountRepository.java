package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ClientUseCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Created by k-kato on 2017/06/21.
 */
public interface ClientUseCountRepository extends JpaRepository<ClientUseCount, Long>, JpaSpecificationExecutor<ClientUseCount> {

	@Query(value = "SELECT SUM(c.recruitment_count), SUM(c.designation_count), "
			+ "SUM(c.recruitment_establishment_count) + SUM(c.designation_establishment_count), "
			+ "SUM(c.monthly_designation_establishment_count) + SUM(c.monthly_recruitment_establishment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE cl.agency_id=:agencyId "
			,nativeQuery = true)
	List<Long> countClientData(@Param("agencyId") Long agencyId);

	@Query(value = "SELECT SUM(c.recruitment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE cl.agency_id=:agencyId "
			,nativeQuery = true)
	Integer sumApplicationCount(@Param("agencyId") Long agencyId);

	@Query(value = "SELECT SUM(c.designation_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE cl.agency_id=:agencyId "
			,nativeQuery = true)
	Integer sumDesignationCount(@Param("agencyId") Long agencyId);

	@Query(value = "SELECT SUM(c.recruitment_establishment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE cl.agency_id=:agencyId "
			,nativeQuery = true)
	Integer sumApplicationEstablishmentCount(@Param("agencyId") Long agencyId);

	@Query(value = "SELECT SUM(c.designation_establishment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE cl.agency_id=:agencyId "
			,nativeQuery = true)
	Integer sumDesignationEstablishmentCount(@Param("agencyId") Long agencyId);

	@Query(value = "SELECT SUM(c.monthly_recruitment_establishment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE cl.agency_id=:agencyId "
			,nativeQuery = true)
	Integer sumMonthlyApplicationEstablishmentCount(@Param("agencyId") Long agencyId);

	@Query(value = "SELECT SUM(c.monthly_designation_establishment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE cl.agency_id=:agencyId "
			,nativeQuery = true)
	Integer sumMonthlyDesignationEstablishmentCount(@Param("agencyId") Long agencyId);
	
	/*全クライアントの登録された累積指名案件数*/
	@Query(value = "SELECT SUM(c.designation_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			,nativeQuery = true)
	Integer sumAllDesignationCount();
	
	/*全クライアントの当月までのオファー実績アカウント数*/
	@Query(value = "SELECT COUNT(*) FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id WHERE c.recruitment_count > 0 OR c.designation_count > 0 "
			,nativeQuery = true)
	Integer offerClientCount();
	
	/*全クライアントの登録された今月の募集案件数*/
	@Query(value = "SELECT SUM(c.monthly_recruitment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			,nativeQuery = true)
	Integer sumMonthlyApplicationCount();
	
	/*全クライアントの登録された今月の指名案件数*/
	@Query(value = "SELECT SUM(c.monthly_designation_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			,nativeQuery = true)
	Integer sumMonthlyDesignationCount();
	
	/*全クライアントの今月のオファー実績アカウント数*/
	@Query(value = "SELECT COUNT(*) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			+ "WHERE c.monthly_recruitment_count > 0 "
			+ "OR c.monthly_designation_count > 0 "
			,nativeQuery = true)
	Integer monthlyOfferClientCount();
	
	/*全クライアントの累積起用確定募集件数*/
	@Query(value = "SELECT SUM(c.recruitment_establishment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			,nativeQuery = true)
	Integer allApplicationEstablishmentCount();
	
	/*全クライアントの累積起用確定指名件数*/
	@Query(value = "SELECT SUM(c.designation_establishment_count) "
			+ "FROM client_use_count c LEFT JOIN client cl ON c.client_id=cl.user_id "
			,nativeQuery = true)
	Integer allDesignationEstablishmentCount();
	
}
