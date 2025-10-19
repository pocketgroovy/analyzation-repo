package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.CCJobTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * CCJobTemplateRepository created by HBLAB
 */
public interface CCJobTemplateRepository extends JpaRepository<CCJobTemplate, Long>, JpaSpecificationExecutor<CCJobTemplate> {

	@Query("SELECT c FROM CCJobTemplate c WHERE c.jobTemplateId = :jobTemplateId")
	CCJobTemplate findCCJobTemplate(@Param("jobTemplateId") Long jobTemplateId);

	void deleteByJobTemplateId(Long jobTemplateId);

}
