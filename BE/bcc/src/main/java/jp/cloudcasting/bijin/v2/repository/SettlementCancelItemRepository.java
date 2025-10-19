package jp.cloudcasting.bijin.v2.repository;

import jp.cloudcasting.bijin.v2.entity.SettlementCancelItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SettlementCancelItemRepository extends JpaRepository<SettlementCancelItemEntity, Long> {}
