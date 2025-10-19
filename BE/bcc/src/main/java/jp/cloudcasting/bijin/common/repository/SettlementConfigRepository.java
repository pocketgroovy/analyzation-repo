package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.cloudcasting.bijin.common.entity.SettlementConfig;
import java.util.*;

/**
 * service テーブルリポジトリ
 */
public interface SettlementConfigRepository extends JpaRepository<SettlementConfig, Long> {
    @Query(value = "SELECT * FROM settlement_config WHERE status = :status AND (start_datetime <= NOW() OR start_datetime IS NULL) ORDER BY start_datetime DESC, id DESC LIMIT 1", nativeQuery = true)
    SettlementConfig limitOneByStatusOrderByStartDatetimeAndIdDesc(@Param("status") byte status);
    
    //案件登録日時時点でのCCサービス利用料を取得
    @Query(value = "SELECT * FROM settlement_config WHERE status = :status AND (start_datetime <= :jobRegisterDatetime OR start_datetime IS NULL) ORDER BY start_datetime DESC, id DESC LIMIT 1", nativeQuery = true)
    SettlementConfig limitOneByJobRegisterDatetimeOrderByStartDatetimeAndIdDesc(@Param("status") byte status, @Param("jobRegisterDatetime") Date jobRegisterDatetime);
}
