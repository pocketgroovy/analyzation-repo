package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.AllianceJobTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * AllianceJobTemplate created by HBLAB
 */
public interface AllianceJobTemplateRepository extends JpaRepository<AllianceJobTemplate, Long>, JpaSpecificationExecutor<AllianceJobTemplate> {

	@Query(value = "SELECT aj FROM AllianceJobTemplate aj WHERE  aj.jobTemplateId = :jobTemplateId")
	List<AllianceJobTemplate> findAllAllianceOfJobTemplate(@Param("jobTemplateId") Long jobTemplateId);

	void deleteAllByJobTemplateId(Long jobTemplateId);
}
