package jp.cloudcasting.bijin.common.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.cloudcasting.bijin.common.entity.ModelSubProfile;

/**
 * service テーブルリポジトリ
 */
public interface ModelSubProfileRepository extends JpaRepository<ModelSubProfile, Long>, JpaSpecificationExecutor<ModelSubProfile> {
    @Query("SELECT m FROM ModelSubProfile m WHERE m.modelId = :modelId")
    Optional<ModelSubProfile> findOne(@Param("modelId") long modelId);
}