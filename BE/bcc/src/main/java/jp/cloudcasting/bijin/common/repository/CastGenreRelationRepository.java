package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastGenre;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigInteger;
import java.util.List;

/**
 * CastGenreRelationRepository created by suginohara
 */
public interface CastGenreRelationRepository extends JpaRepository<CastGenreRelation, Long>, JpaSpecificationExecutor<CastGenreRelation> {

    @Query(value = "SELECT cgr.genre_id FROM cast_genre_relation cgr WHERE model_id = :userId", nativeQuery = true)
    List<BigInteger> findCastGenreIdByUserId(@Param("userId") long userId);
}
