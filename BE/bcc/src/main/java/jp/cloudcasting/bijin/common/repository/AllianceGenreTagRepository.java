package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AllianceGenreTag;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


public interface AllianceGenreTagRepository extends JpaRepository<AllianceGenreTag, Long>, JpaSpecificationExecutor<AllianceGenreTag> {
    
    @Query(value = "SELECT tag_id FROM alliance_genre_tag WHERE alliance_id = :allianceId" , nativeQuery = true)
    List<Long> getGenreTagListByAllianceId(@Param("allianceId") long allianceId);

}
