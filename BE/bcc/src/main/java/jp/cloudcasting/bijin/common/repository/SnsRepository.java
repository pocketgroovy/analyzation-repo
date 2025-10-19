package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Sns;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;


/**
 * service テーブルリポジトリ
 */
public interface SnsRepository extends JpaRepository<Sns, Long>, JpaSpecificationExecutor<Sns> {

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE sns SET line_access_token = null WHERE model_id = :modelId",nativeQuery=true)
    void updateLineAcessToken(@Param("modelId") long modelId);

    @Query(value = "SELECT s.* FROM sns s JOIN model m ON m.user_id = s.model_id WHERE m.profile_code = :profileCode", nativeQuery = true)
    Sns findSnsByProfileCode(String profileCode);

    @Query(value = "select s.line_access_token from sns s where s.model_id = :modelId limit 1", nativeQuery = true)
    String getLineAccessTokenByModelId(@Param("modelId") Long modelId);
}
