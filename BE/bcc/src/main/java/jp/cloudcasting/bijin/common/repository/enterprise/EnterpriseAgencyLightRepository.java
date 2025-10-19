package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseAgencyLight;

/**
 * エンタープライズエージェンシー
 */
public interface EnterpriseAgencyLightRepository extends JpaRepository<EnterpriseAgencyLight, Long>, JpaSpecificationExecutor<EnterpriseAgencyLight>  {

    /**
     * エージェンシー取得
     *
     * @param pageable
     * @return
     */
    //@Query("SELECT e FROM EnterpriseAgencyLight e WHERE e.deleteFlag = 0")
    @Query(value = "SELECT id, email, name, code, user_id FROM agency WHERE delete_flag = 0", nativeQuery = true)
    List<EnterpriseAgencyLight> findAgencyLight();

}
