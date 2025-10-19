package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AllianceCustom;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface AllianceCustomRepository extends JpaRepository<AllianceCustom, Long>, JpaSpecificationExecutor<AllianceCustom> {
    Optional<AllianceCustom> findById(long id);  
    
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM alliance_genre_tag Where alliance_id = :id", nativeQuery = true)
    void deleteAllianceGenreTag(@Param("id") long id);  
    
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "INSERT INTO alliance_genre_tag (alliance_id, tag_id) VALUES (:Id, :tagId)", nativeQuery = true)
    void registerAllianceGenreTag(@Param("Id") long Id, @Param("tagId") long tagId);

    @Query(value = "SELECT ac.* FROM alliance_custom ac INNER JOIN alliance a ON ac.alliance_id = a.id WHERE a.subdomain = :subdomain", nativeQuery = true)
    AllianceCustom findAllianceCustomBySubdomain(@Param("subdomain") String subdomain);

}
