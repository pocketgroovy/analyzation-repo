package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobSimple;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface JobSimpleRepository extends JpaRepository<JobSimple, Long>, JpaSpecificationExecutor<JobSimple> {

    @Query(value = "SELECT o.job_id FROM job j JOIN offer o ON o.job_id = j.id WHERE o.recommend_id = :recommendId AND j.approval_status = 0 AND j.delete_flg = 0 ORDER BY o.id DESC LIMIT 1", nativeQuery = true)
    Long findJobIdByRecommendId (Long recommendId);
}
