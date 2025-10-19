package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.common.entity.JobForSubscriberLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface JobForSubscriberLoginRepository extends JpaRepository<JobForSubscriberLogin, Long>, JpaSpecificationExecutor<JobForSubscriberLogin> {

    @Query(value = "SELECT j.id, j.job_name, j.work_end_datetime  FROM job j WHERE j.id = :jobId LIMIT 1", nativeQuery = true)
    JobForSubscriberLogin getJobForSubscriberLogin(@Param("jobId") long jobId);

}