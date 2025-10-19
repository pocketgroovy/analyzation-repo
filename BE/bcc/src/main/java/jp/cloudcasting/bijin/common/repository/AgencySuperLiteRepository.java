package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AgencySuperLite;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * agency テーブルリポジトリ
 */
public interface AgencySuperLiteRepository extends JpaRepository<AgencySuperLite, Long>, JpaSpecificationExecutor<AgencySuperLite>  {
	
	Optional<AgencySuperLite> findByAgencyCode(String agencyCode);

}
