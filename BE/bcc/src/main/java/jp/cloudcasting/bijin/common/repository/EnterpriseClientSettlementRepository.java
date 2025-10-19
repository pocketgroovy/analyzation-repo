package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.cloudcasting.bijin.common.entity.EnterpriseClientSettlement;

/**
 * EnterpriseClientSettlement テーブルリポジトリ
 */
public interface EnterpriseClientSettlementRepository extends JpaRepository<EnterpriseClientSettlement, Long>, JpaSpecificationExecutor<EnterpriseClientSettlement> {

    // 存在チェック
    @Query("SELECT COUNT(cs.clientId) FROM EnterpriseClientSettlement cs WHERE cs.clientId = :clientId")
        int checkExistClientSettlement(@Param("clientId") Long clientId);

}
