package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import jp.cloudcasting.bijin.common.entity.ClientSettlement;

/**
 * ClientSettlement テーブルリポジトリ
 */
public interface ClientSettlementRepository extends JpaRepository<ClientSettlement, Long>, JpaSpecificationExecutor<ClientSettlement> {

}
