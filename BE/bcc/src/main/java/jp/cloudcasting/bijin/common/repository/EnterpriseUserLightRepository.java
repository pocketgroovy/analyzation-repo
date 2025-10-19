package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.EnterpriseUserLight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * EnterpriseUserLight テーブルリポジトリ
 */
public interface EnterpriseUserLightRepository extends JpaRepository<EnterpriseUserLight, Long>, JpaSpecificationExecutor<EnterpriseUserLight> {
    
        // ユーザーIDでユーザーの有無チェック
        @Query("SELECT COUNT(u.id) FROM EnterpriseUserLight u WHERE u.id = :userId")
        int checkExistUser(@Param("userId") Long userId);

}
