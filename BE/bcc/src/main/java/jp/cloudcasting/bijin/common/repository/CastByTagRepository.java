package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CastByTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


public interface CastByTagRepository extends JpaRepository<CastByTag, Long>, JpaSpecificationExecutor<CastByTag> {


    @Query(value = "SELECT m.user_id, u.name, m.profile_code, m.bms_image_hash1, m.catch_copy FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN user_genre_tag ut ON m.user_id= ut.user_id WHERE u.user_status = 1 AND ut.status = 1 AND ut.tag_id = :tagId ORDER BY RAND() LIMIT 12", nativeQuery = true)
    List<CastByTag> findCastByTag(@Param("tagId") int tagId);

    @Query(value = "SELECT m.user_id, u.name, m.profile_code, m.bms_image_hash1, m.catch_copy FROM model m INNER JOIN user u ON m.user_id = u.id INNER JOIN user_genre_tag ut ON m.user_id= ut.user_id WHERE u.user_status = 1 AND ut.status = 1 AND ut.tag_id = :tagId ORDER BY RAND() LIMIT 6", nativeQuery = true)
    List<CastByTag> findCastByTagForOfferRegistrationForm(@Param("tagId") int tagId);

}