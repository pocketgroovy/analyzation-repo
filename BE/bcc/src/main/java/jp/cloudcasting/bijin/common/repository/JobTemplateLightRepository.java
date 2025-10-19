package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobTemplateLight;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface JobTemplateLightRepository extends JpaRepository<JobTemplateLight, Long>, JpaSpecificationExecutor<JobTemplateLight> {

    //HBLAB 20210311 Change conditions to show job templates in difference environments
    @Query(value = "SELECT * FROM job_template jb INNER JOIN offer_type ot ON ot.value = jb.offer_type INNER JOIN cc_job_template cj ON jb.id = cj.job_template_id ORDER BY jb.special DESC, jb.order_num ASC", nativeQuery = true)
    List<JobTemplateLight> findJobTemplates();

    @Query(value = "SELECT * FROM job_template jb INNER JOIN offer_type ot ON ot.value = jb.offer_type INNER JOIN cc_job_template cj ON jb.id = cj.job_template_id WHERE jb.offer_type = :offerType ORDER BY jb.special DESC, jb.order_num ASC", nativeQuery = true)
    List<JobTemplateLight> findJobTemplatesByOfferType(@Param("offerType") String offerType);

    @Query(value = "SELECT * FROM job_template jb INNER JOIN offer_type ot ON ot.value = jb.offer_type INNER JOIN alliance_job_template aj ON jb.id = aj.job_template_id WHERE aj.alliance_id = :allianceId ORDER BY jb.special DESC, jb.order_num ASC", nativeQuery = true)
    List<JobTemplateLight> findAllianceJobTemplates(@Param("allianceId") Long allianceId);

    @Query(value = "SELECT * FROM job_template jb INNER JOIN offer_type ot ON ot.value = jb.offer_type INNER JOIN alliance_job_template aj ON jb.id = aj.job_template_id WHERE aj.alliance_id = :allianceId AND jb.offer_type = :offerType ORDER BY jb.special DESC, jb.order_num ASC", nativeQuery = true)
    List<JobTemplateLight> findAllianceJobTemplatesByOfferType(@Param("offerType") String offerType, @Param("allianceId") Long allianceId);

}
