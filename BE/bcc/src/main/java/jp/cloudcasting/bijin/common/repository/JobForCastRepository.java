package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobForCast;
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
public interface JobForCastRepository extends JpaRepository<JobForCast, Long>, JpaSpecificationExecutor<JobForCast> {

        
    // 新着案件を5件取得(agencyCodeあり)【プロダクション】※アライアンス案件の場合はキャストのタグを考慮する
    // hblab add ,oi.audition_flag , oi.audition_external_link_flag and LEFT OUTER JOIN offer_item oi ON oi.job_id = j.id 01/03/2021
    @Query(value = "SELECT DISTINCT j.id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img ,oi.audition_flag, oi.audition_external_link_flag, j.work_start_datetime, j.job_catch_copy, j.appearance_fee FROM job j INNER JOIN user u ON j.client_id = u.id INNER JOIN offer_item oi ON oi.job_id = j.id INNER JOIN client c ON u.id = c.user_id LEFT JOIN agency a ON u.id = a.user_id LEFT JOIN enterprise_jobs_tags ejt ON j.id = ejt.job_id LEFT JOIN enterprise_tags et ON ejt.tag_id = et.id LEFT JOIN enterprise_models_tags emt ON et.id = emt.tag_id LEFT OUTER JOIN alliance_genre_tag agt ON u.alliance_id = agt.alliance_id LEFT OUTER JOIN (SELECT tag_id FROM user_genre_tag ugt INNER JOIN model m ON m.user_id = ugt.user_id WHERE m.profile_code = :profileCode AND ugt.status = 1 ) ut ON ut.tag_id = agt.tag_id WHERE j.job_type = 0 AND j.approval_status = 2  AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() AND ((j.set_limit = 0 AND ((ejt.tag_id IS NULL AND (u.type_id = 1 OR c.agency_code = :agencyCode OR a.code = :agencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) OR (j.set_limit = 2 AND j.show_agencies LIKE CONCAT('%',:agencyCode,'%') )) AND (u.alliance_id IS NULL OR (u.alliance_id IS NOT NULL AND agt.tag_id IS NOT NULL AND ut.tag_id IS NOT NULL)) AND j.id not in (select distinct jnpbt2.job_id from job_not_public_by_tag jnpbt2 where jnpbt2.tag_id in (select t.tag_id from user_genre_tag t where t.user_id = :userId and t.status = 1)) GROUP BY j.id ORDER BY j.recruitment_start_datetime DESC LIMIT 5", nativeQuery = true)
    List<JobForCast> getOrganizerNewArrivalJobsByAgencyCodeAndCastTag(@Param("agencyCode") String agencyCode, @Param("profileCode") String profileCode, @Param("userId") Long userId);

    // 新着案件を5件取得(agencyCodeあり)【代理店】※アライアンス案件の場合はキャストのタグを考慮する
    // hblab add ,oi.audition_flag , oi.audition_external_link_flag and LEFT OUTER JOIN offer_item oi ON oi.job_id = j.id 01/03/2021
    @Query(value = "SELECT DISTINCT j.id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img ,oi.audition_flag , oi.audition_external_link_flag, j.work_start_datetime, j.job_catch_copy, j.appearance_fee FROM job j INNER JOIN user u ON j.client_id = u.id INNER JOIN client c ON u.id = c.user_id LEFT JOIN agency a ON u.id = a.user_id LEFT JOIN enterprise_jobs_tags ejt ON j.id = ejt.job_id INNER JOIN offer_item oi ON oi.job_id = j.id LEFT JOIN enterprise_tags et ON ejt.tag_id = et.id LEFT JOIN enterprise_models_tags emt ON et.id = emt.tag_id LEFT OUTER JOIN alliance_genre_tag agt ON u.alliance_id = agt.alliance_id LEFT OUTER JOIN (SELECT tag_id FROM user_genre_tag ugt INNER JOIN model m ON m.user_id = ugt.user_id WHERE m.profile_code = :profileCode AND ugt.status = 1 ) ut ON ut.tag_id = agt.tag_id WHERE j.job_type = 0 AND j.approval_status = 2  AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() AND (((j.set_limit = 0 OR j.set_limit = 1 ) AND ((ejt.tag_id IS NULL AND (u.type_id = 1 OR c.agency_code = :agencyCode OR a.code = :agencyCode)) OR (ejt.tag_id IS NOT NULL AND emt.profile_code = :profileCode))) OR (j.set_limit = 2 AND j.show_agencies LIKE CONCAT('%',:agencyCode,'%') )) AND (u.alliance_id IS NULL OR (u.alliance_id IS NOT NULL AND agt.tag_id IS NOT NULL AND ut.tag_id IS NOT NULL)) AND j.id not in (select distinct jnpbt2.job_id from job_not_public_by_tag jnpbt2 where jnpbt2.tag_id in (select t.tag_id from user_genre_tag t where t.user_id = :userId and t.status = 1)) GROUP BY j.id ORDER BY j.recruitment_start_datetime DESC LIMIT 5", nativeQuery = true)
    List<JobForCast> getAgencyNewArrivalJobsByAgencyCodeAndCastTag(@Param("agencyCode") String agencyCode, @Param("profileCode") String profileCode, @Param("userId") Long userId);

    // 新着案件を5件取得(agencyCodeなし)※アライアンス案件の場合はキャストのタグを考慮する
    // hblab add ,oi.audition_flag , oi.audition_external_link_flag and LEFT OUTER JOIN offer_item oi ON oi.job_id = j.id 25/02/2021
    @Query(value = "SELECT DISTINCT j.id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img,oi.audition_flag , oi.audition_external_link_flag, j.work_start_datetime, j.job_catch_copy, j.appearance_fee FROM job j INNER JOIN user u ON j.client_id = u.id LEFT OUTER JOIN alliance_genre_tag agt ON u.alliance_id = agt.alliance_id INNER JOIN offer_item oi ON oi.job_id = j.id LEFT OUTER JOIN (SELECT tag_id FROM user_genre_tag ugt INNER JOIN model m ON m.user_id = ugt.user_id WHERE m.profile_code = :profileCode AND ugt.status = 1 ) ut ON ut.tag_id = agt.tag_id WHERE j.job_type = 0 AND j.approval_status = 2 AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() AND ((j.set_limit = 0 AND u.type_id = 1) OR j.set_limit = 1) AND (u.alliance_id IS NULL OR (u.alliance_id IS NOT NULL AND agt.tag_id IS NOT NULL AND ut.tag_id IS NOT NULL)) AND j.id not in (select distinct jnpbt2.job_id from job_not_public_by_tag jnpbt2 where jnpbt2.tag_id in (select t.tag_id from user_genre_tag t where t.user_id = :userId and t.status = 1)) ORDER BY j.recruitment_start_datetime DESC LIMIT 5", nativeQuery = true)
    List<JobForCast> getNewArrivalJobsByCastTag(@Param("profileCode") String profileCode, @Param("userId") Long userId);

    // おすすめ案件の取得
    @Query(value = "SELECT j.id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img ,oi.audition_flag , oi.audition_external_link_flag, j.work_start_datetime, j.job_catch_copy, j.appearance_fee FROM job j LEFT OUTER JOIN offer_item oi ON oi.job_id = j.id WHERE j.approval_status = 2 AND j.recommend_level = 1 AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() ORDER BY j.id DESC", nativeQuery = true)
    List<JobForCast> findRecommendJob();

    // 一押し案件の取得
    @Query(value = "SELECT j.id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img ,oi.audition_flag , oi.audition_external_link_flag, j.work_start_datetime, j.job_catch_copy, j.appearance_fee FROM job j LEFT OUTER JOIN offer_item oi ON oi.job_id = j.id WHERE j.approval_status = 2 AND j.recommend_level = 2 AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now() ORDER BY j.id DESC", nativeQuery = true)
    JobForCast findOnePressJob();
    
}