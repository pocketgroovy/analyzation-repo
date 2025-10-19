package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastGenre;
import jp.cloudcasting.bijin.common.entity.CastGenreRelationLight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigInteger;
import java.util.List;

/**
 * CastGenreRelationRepository created by suginohara
 */
public interface CastGenreRelationLightRepository extends JpaRepository<CastGenreRelationLight, Long>, JpaSpecificationExecutor<CastGenreRelationLight> {

    long countByModelId(@Param("modelId") long modelId);
    
}
