package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Agency;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * agency テーブルリポジトリ
 */
public interface AgencyRepository extends JpaRepository<Agency, Long>, JpaSpecificationExecutor<Agency>  {
	
	Optional<Agency> findByAgencyCode(String agencyCode);

	Optional<Agency> findById(long agencyId);

	@Query("SELECT a FROM Agency a WHERE a.email = :email AND a.deleteFlag = 0")
	Optional<Agency> mailCheck(@Param("email") String email);
	
	@Query("SELECT a.id, a.agencyName FROM Agency a WHERE a.deleteFlag = 0")
	List<Agency> findAllAgencyName();

	@Query("SELECT a.agencyCode, a.agencyName FROM Agency a WHERE a.deleteFlag = 0 ORDER BY a.created DESC")
	List<Agency> findAllAgencyCode();
	
	@Query("SELECT a.agencyCode, a.agencyName FROM Agency a WHERE a.deleteFlag = 0 ORDER BY a.created DESC")
	List<Agency> findAllAgencyCodeAndName();

	@Query("SELECT a FROM Agency a WHERE a.deleteFlag = :deleteFlag ORDER BY a.id DESC")
    Page<Agency> findAllAgency(@Param("deleteFlag") boolean deleteFlag,Pageable pageRequest);
	
	@Query("SELECT a FROM Agency a WHERE a.deleteFlag = :deleteFlag AND a.agencyName LIKE %:agencyName% ORDER BY a.id DESC")
    Page<Agency> findAgencyName(@Param("agencyName") String agencyName, @Param("deleteFlag") boolean deleteFlag,Pageable pageRequest);
	
	@Query("SELECT a FROM Agency a WHERE a.deleteFlag = 0")
	List<Agency> findAllAgencyList();	
	
	@Query("SELECT a FROM Agency a WHERE a.agencyCode IN(:codes) ORDER BY a.created DESC")
	List<Agency> findAgencyByCodes(@Param("codes") List<String> codes);

	Boolean existsAgencyByEmailAndDeleteFlag(String email, boolean deleteFlag);
}
