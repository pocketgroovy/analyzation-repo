package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface JobTemplateRepository extends JpaRepository<JobTemplate, Long>, JpaSpecificationExecutor<JobTemplate> {
    //HBLAB 20210311 Add function to get editing job template
    @Query(value = "SELECT j FROM JobTemplate j WHERE j.id = :id")
    JobTemplate findEditingJobTemplate(@Param("id") Long id);
    
}
