package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.EnterpriseAgency;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * EnterpriseAgency テーブルリポジトリ
 */
public interface EnterpriseAgencyRepository extends JpaRepository<EnterpriseAgency, Long>, JpaSpecificationExecutor<EnterpriseAgency>  {

	@Query("SELECT a FROM EnterpriseAgency a WHERE a.userId is null")
	List<EnterpriseAgency> findAllAgencyList();

	@Query("SELECT a FROM EnterpriseAgency a WHERE a.userId = :userId")
	EnterpriseAgency findAgencyByUserId(@Param("userId") long userId);

}
