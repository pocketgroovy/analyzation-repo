package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Extend Website repository
 */
public interface ExtendWebsiteRepository extends JpaRepository<ExtendWebsite, Long>, JpaSpecificationExecutor<ExtendWebsite> {
    @Query("SELECT e FROM ExtendWebsite e WHERE e.modelId = :modelId")
    List<ExtendWebsite> findAllWebsiteByModelId(@Param("modelId") long modelId);

}
