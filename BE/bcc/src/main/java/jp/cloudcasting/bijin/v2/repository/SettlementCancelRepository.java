package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.v2.entity.SettlementCancelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SettlementCancelRepository extends JpaRepository<SettlementCancelEntity, Long> {
    SettlementCancelEntity findByOrderId(Long orderId);
}
