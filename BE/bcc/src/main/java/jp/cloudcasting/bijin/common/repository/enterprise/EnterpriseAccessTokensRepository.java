package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseAccessToken;

/**
 * エンタープライズ用タグ
 */
public interface EnterpriseAccessTokensRepository extends JpaRepository<EnterpriseAccessToken, Long>, JpaSpecificationExecutor<EnterpriseAccessToken>  {

    /**
     * 指定client_idのタグを取得
     *
     * @param pageable
     * @return
     */
    @Query("SELECT e FROM EnterpriseAccessToken e WHERE clientId = :clientId")
    EnterpriseAccessToken findAccessTokenByClientId(@Param("clientId") long clientId);

    @Query("SELECT COUNT(*) FROM EnterpriseAccessToken e WHERE clientId = :clientId")
    int countAccessToken(@Param("clientId") long clientId);

}
