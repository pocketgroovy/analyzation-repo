package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.TagCastlist;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


public interface TagCastlistRepository extends JpaRepository<TagCastlist, Long>, JpaSpecificationExecutor<TagCastlist> {

    Optional<TagCastlist> findById(long id);

    @Query(value="SELECT tag_id FROM tag_castlist where id = :id", nativeQuery = true)
    long findTagIdById(@Param("id") long id);

    @Query(value="SELECT COALESCE(max(id), 0) FROM tag_castlist tcl", nativeQuery = true)
    long findCurrentMaxId();

    @Query("SELECT t FROM TagCastlist t WHERE t.tagId=:tagId AND t.deleteFlag=0")
    TagCastlist findByTagId(@Param("tagId") long tagId);
    
    @Query("SELECT t FROM TagCastlist t WHERE t.tagId=:tagId")
    List<TagCastlist> findByTagIdList(@Param("tagId") long tagId);
    

    @Query("SELECT t FROM TagCastlist t WHERE t.urlCode=:urlCode AND t.deleteFlag=0")
    TagCastlist findByUrlCode(@Param("urlCode") String urlCode);

    @Query("SELECT COUNT(t) FROM TagCastlist t WHERE t.urlCode=:urlCode and t.deleteFlag=0")
    int numCountOfHitsForUrlCode(@Param("urlCode") String urlCode);

    @Query(value="SELECT * FROM tag_castlist WHERE delete_flag=0 AND rank IS NOT NULL ORDER BY rank ASC LIMIT 10", nativeQuery = true)
    List<TagCastlist> findByRank();

    @Query("SELECT t FROM TagCastlist t WHERE t.deleteFlag=0 AND t.available=1 AND (t.postingStartDate IS NULL OR t.postingStartDate <= now()) AND (t.postingEndDate IS NULL OR t.postingEndDate >= now()) ORDER BY COALESCE(t.rank,9999999999) ASC, t.createdAt DESC")
    List<TagCastlist> findActiveAll();

    @Query("SELECT t FROM TagCastlist t WHERE t.genretag.negativeFlag = 0 AND t.deleteFlag=0 AND t.available=1 AND (t.postingStartDate IS NULL OR t.postingStartDate <= now()) AND (t.postingEndDate IS NULL OR t.postingEndDate >= now()) ORDER BY COALESCE(t.rank,9999999999) ASC, t.createdAt DESC")
    List<TagCastlist> findActiveAndPositive();

    @Query(value = "select * from tag_castlist where delete_flag = 0 and id in (58, 42, 150, 21, 20, 19, 48, 69, 45, 142, 152, 39, 43, 16, 68, 2, 44, 3) order by case id when 58 then 1 when 42 then 2 when 150 then 3 when 21 then 4 when 20 then 5 when 19 then 6 when 48 then 7 when 69 then 8 when 45 then 9 when 142 then 10 when 152 then 11 when 39 then 12 when 43 then 13 when 16 then 14 when 68 then 15 when 2 then 16 when 44 then 17 when 3 then 18 else 19 end", nativeQuery = true)
    List<TagCastlist> findSelected();
    
    @Modifying(clearAutomatically = true)
	@Transactional
	@Query(value = "DELETE FROM tag_castlist where tag_id in (:ids) ", nativeQuery = true)
	void deletebyTagIds(@Param("ids") List<Long> ids);

}
