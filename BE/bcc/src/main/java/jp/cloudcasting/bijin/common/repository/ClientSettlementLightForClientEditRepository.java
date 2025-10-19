package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jp.cloudcasting.bijin.common.entity.ClientSettlementLightForClientEdit;

public interface ClientSettlementLightForClientEditRepository extends JpaRepository<ClientSettlementLightForClientEdit, Long>, JpaSpecificationExecutor<ClientSettlementLightForClientEdit> {
    @Query(value = "SELECT client_id, payment_type, account_type FROM client_settlement WHERE client_id = :id", nativeQuery = true)
    ClientSettlementLightForClientEdit findSettlementAccountTypeByUserId(@Param("id") long id);
}
