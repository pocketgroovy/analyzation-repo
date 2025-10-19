package jp.cloudcasting.bijin.common.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.cloudcasting.bijin.common.entity.EnterpriseJobsTags;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;

public interface EnterpriseJobsTagsRepository extends JpaRepository<EnterpriseJobsTags, Long>, JpaSpecificationExecutor<EnterpriseJobsTags> {

    // タグ取得
    @Query(value = "SELECT * FROM enterprise_jobs_tags WHERE job_id = :jobId AND tag_id = :tagId", nativeQuery=true)
    EnterpriseJobsTags getEnterpriseJobsTags(@Param("jobId") long jobId, @Param("tagId") int tagId);

    // jobIdに一致するレコード取得
    List<EnterpriseJobsTags> findByJobIdInOrderByTagIdAsc(long jobId);
}
