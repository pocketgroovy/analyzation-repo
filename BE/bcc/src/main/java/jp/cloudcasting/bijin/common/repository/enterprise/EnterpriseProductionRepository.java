package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseProduction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * エンタープライズエージェンシー
 */
public interface EnterpriseProductionRepository extends JpaRepository<EnterpriseProduction, Long>, JpaSpecificationExecutor<EnterpriseProduction>  {
	@Query(value = "SELECT c.*, u.name, u.kana, u.email FROM client c JOIN user u ON c.user_id = u.id WHERE c.user_id = :userId", nativeQuery = true)
	EnterpriseProduction findEnterpriseProductionProfileByUserId(long userId);
}
