package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseAgencyLight;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseProductionLight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * エンタープライズエージェンシー
 */
public interface EnterpriseProductionLightRepository extends JpaRepository<EnterpriseProductionLight, Long>, JpaSpecificationExecutor<EnterpriseProductionLight>  {

    /**
     * エージェンシー取得
     *
     * @param pageable
     * @return
     */
    @Query(value = "SELECT u.id AS id, u.email AS email, u.name AS name, c.agency_code AS agency_code, c.user_id AS user_id FROM client c INNER JOIN user u ON c.user_id = u.id WHERE u.user_status = 1 AND c.agency_code IS NOT NULL", nativeQuery = true)
    List<EnterpriseProductionLight> findProductionLight();

}
