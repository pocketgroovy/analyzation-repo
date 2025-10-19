package jp.cloudcasting.bijin.common.repository;

import java.util.List;

import io.lettuce.core.dynamic.annotation.Param;
import jp.cloudcasting.bijin.common.entity.IndustryTypeAndMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface IndustryTypeAndMaterialRepository extends JpaRepository<IndustryTypeAndMaterial, Long>, JpaSpecificationExecutor<IndustryTypeAndMaterial> {

    @Query(value = "SELECT IFNULL(gt.name,'タグが存在しません') as tag_name, i.tag_id, i.name, i.id   FROM industry_type_and_material i LEFT JOIN genre_tag gt ON i.tag_id = gt.id ORDER BY i.id" ,nativeQuery = true)
    List<IndustryTypeAndMaterial> findAll();

    @Modifying
    @Query(value = "UPDATE IndustryTypeAndMaterial SET tagId = :tagId WHERE id = :id")
    void  updateTagId(@Param("tagId") long tagId, @Param("id") long id);

    @Query(value = "UPDATE industry_type_and_material i  SET i.tag_id = :tagId  WHERE i.tag_id is Null or i.tag_id = (select tag_default from genre_tag_default limit 1)", nativeQuery = true)
    @Modifying
    @Transactional
    void updateDefaultTagIndustryTypeAndMaterial(@org.springframework.data.repository.query.Param("tagId") long tagId );
}
