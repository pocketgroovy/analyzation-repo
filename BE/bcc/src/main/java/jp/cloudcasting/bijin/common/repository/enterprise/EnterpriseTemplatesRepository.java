package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseTemplates;


/**
 * エンタープライズ用テンプレート
 */
public interface EnterpriseTemplatesRepository extends JpaRepository<EnterpriseTemplates, Long>, JpaSpecificationExecutor<EnterpriseTemplates>  {

    /**
     * 指定user_idのテンプレートを取得
     *
     * @param pageable
     * @return
     */
    @Query(value = "SELECT * FROM enterprise_templates WHERE created_by = :userId ORDER BY created_at ASC", nativeQuery = true)
    List<EnterpriseTemplates> findTemplatesByUserIdOrderByCreateAt(@Param("userId") long userId);

    /**
     * 指定user_idかつidのテンプレート
     *
     * @param id
     * @return
     */
    @Query("SELECT et FROM EnterpriseTemplates et WHERE createdBy = :userId AND id = :id")
    EnterpriseTemplates findTemplateBycreatedByAndId(@Param("userId") long userId, @Param("id") int id);

}
