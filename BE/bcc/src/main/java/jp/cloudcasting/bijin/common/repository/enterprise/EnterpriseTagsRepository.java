package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseTags;


/**
 * エンタープライズ用タグ
 */
public interface EnterpriseTagsRepository extends JpaRepository<EnterpriseTags, Long>, JpaSpecificationExecutor<EnterpriseTags>  {

    /**
     * 全てのタグを取得
     *
     * @param pageable
     * @return
     */
    @Query("SELECT et FROM EnterpriseTags et ORDER BY et.createdAt DESC")
    Page<EnterpriseTags> findAll(Pageable pageable);

    /**
     * 指定user_idのタグを取得
     *
     * @param pageable
     * @return
     */
    @Query("SELECT et FROM EnterpriseTags et WHERE createdBy = :userId AND label like :query")
    Page<EnterpriseTags> findTagsByUserId(@Param("userId") long userId, @Param("query") String query, Pageable pageable);

    /**
     * 指定IDのタグ
     *
     * @param id
     * @return
     */
    @Query("SELECT et FROM EnterpriseTags et WHERE id = :id")
    EnterpriseTags findTagById(@Param("id") int id);

    /**
     * 指定user_idのタグを取得
     *
     * @param pageRequest
     * @return
     */
    @Query("SELECT et FROM EnterpriseTags et WHERE createdBy = :userId ORDER BY et.createdAt DESC")
    List<EnterpriseTags> findTagsListByUserId(@Param("userId") long userId);

    /**
     * 指定job_idのタグを取得
     *
     * @param pageRequest
     * @return
     */
	@Query(value="SELECT * FROM enterprise_tags et INNER JOIN enterprise_jobs_tags ejt ON et.id = ejt.tag_id WHERE ejt.job_id = :jobId ORDER BY created_at ASC", nativeQuery = true)
    List<EnterpriseTags> findTagsListByJobId(@Param("jobId") long jobId);

    /**
     * 指定IDのタグ削除
     *
     * @param id
     * @return
     */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("DELETE FROM EnterpriseTags emt WHERE id = :id")
    void deleteTagById(@Param("id") int id);
}
