package jp.cloudcasting.bijin.common.repository.enterprise;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseModelsTags;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseModelsTagsPK;


/**
 * エンタープライズ用タグ
 */
public interface EnterpriseModelsTagsRepository extends JpaRepository<EnterpriseModelsTags, EnterpriseModelsTagsPK>, JpaSpecificationExecutor<EnterpriseModelsTagsPK>  {
    /**
     * 指定IDのタグ
     *
     * @param id
     * @return
     */
    @Query("SELECT emt FROM EnterpriseModelsTags emt WHERE tag_id = :tag_id")
    EnterpriseModelsTags findTagById(@Param("tag_id") int tag_id);

    /**
     * 指定IDのタグ削除
     *
     * @param id
     * @return
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("DELETE FROM EnterpriseModelsTags emt WHERE tag_id = :tag_id")
    void deleteTagById(@Param("tag_id") int tag_id);
}
