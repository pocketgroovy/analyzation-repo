package jp.cloudcasting.bijin.common.repository;

import io.lettuce.core.dynamic.annotation.Param;
import jp.cloudcasting.bijin.common.entity.JobNotPublicByTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface JobNotPublicByTagRepository extends JpaRepository<JobNotPublicByTag, Long> {
    @Query(value = "select t.tag_id from job_not_public_by_tag t where t.job_id = :jobId", nativeQuery = true)
    Iterable<Integer> findTagsByJobId(@Param("jobId") long jobId);

    @Query(value = "delete from job_not_public_by_tag where job_id = :jobId", nativeQuery = true)
    @Modifying
    void deleteByJobId(@Param("jobId") long jobId);
}
