package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.EnterpriseJobForCast;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * service テーブルリポジトリ
 */
public interface EnterpriseJobForCastRepository extends JpaRepository<EnterpriseJobForCast, Long>, JpaSpecificationExecutor<EnterpriseJobForCast> {

    // EP募集オファー【プロダクション】
    @Query(value = "SELECT j.id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.work_start_datetime, j.recommend_img, j.appearance_fee FROM job j INNER JOIN user u ON j.client_id = u.id INNER JOIN client c ON u.id = c.user_id LEFT JOIN agency a ON u.id = a.user_id LEFT JOIN enterprise_jobs_tags ejt ON j.id = ejt.job_id LEFT JOIN enterprise_tags et ON ejt.tag_id = et.id LEFT JOIN enterprise_models_tags emt ON et.id = emt.tag_id WHERE j.job_type = 0 AND j.approval_status = 2 AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() AND (j.set_limit = 0 AND ((ejt.tag_id IS NULL AND (c.agency_code = :agencyCode OR a.code = :agencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) AND j.id not in (select distinct jnpbt2.job_id from job_not_public_by_tag jnpbt2 where jnpbt2.tag_id in (select t.tag_id from user_genre_tag t where t.user_id = :userId and t.status = 1)) GROUP BY j.id ORDER BY j.recruitment_start_datetime ASC", nativeQuery = true)
    List<EnterpriseJobForCast> getEnterpriseJobsForProduction(@Param("agencyCode") String agencyCode, @Param("profileCode") String profileCode, @Param("userId") Long userId);

    // EP募集オファー【代理店】
    @Query(value = "SELECT j.id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.work_start_datetime, j.recommend_img, j.appearance_fee FROM job j INNER JOIN user u ON j.client_id = u.id INNER JOIN client c ON u.id = c.user_id LEFT JOIN agency a ON u.id = a.user_id LEFT JOIN enterprise_jobs_tags ejt ON j.id = ejt.job_id LEFT JOIN enterprise_tags et ON ejt.tag_id = et.id LEFT JOIN enterprise_models_tags emt ON et.id = emt.tag_id WHERE j.job_type = 0 AND j.approval_status = 2 AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() AND ((j.set_limit = 0 OR j.set_limit = 1) AND ((ejt.tag_id IS NULL AND (c.agency_code = :agencyCode OR a.code = :agencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) GROUP BY j.id ORDER BY j.recruitment_start_datetime ASC", nativeQuery = true)
    List<EnterpriseJobForCast> getEnterpriseJobsForAgency(@Param("agencyCode") String agencyCode, @Param("profileCode") String profileCode);

}