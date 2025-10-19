package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.JobForTodo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface JobForTodoRepository extends JpaRepository<JobForTodo, Long>, JpaSpecificationExecutor<JobForTodo> {

    // 新着メッセージ取得（募集案件）
    @Query(value = "SELECT j.id, s.id as subscriber_id, null as offer_id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img, j.job_token, MAX(m.sender_datetime) as created FROM subscriber s LEFT JOIN job j ON j.id = s.job_id LEFT JOIN message m ON m.subscriber_id = s.id WHERE s.profile_code = :profileCode AND m.read_flg = 0 AND m.receiver_id = :userId GROUP BY m.subscriber_id", nativeQuery = true)
    List<JobForTodo> getJobOfMessage(@Param("profileCode") String profileCode, @Param("userId") Long userId);
    
    // 新着メッセージ取得（指名案件）
    @Query(value = "SELECT j.id, null as subscriber_id, o.id as offer_id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img, j.job_token, MAX(m.sender_datetime) as created FROM offer o LEFT JOIN message m ON m.offer_id = o.id LEFT JOIN job j ON j.id = o.job_id WHERE o.receiver_id = :userId AND m.read_flg = 0 AND m.receiver_id = :userId GROUP BY m.offer_id", nativeQuery = true)
    List<JobForTodo> getOfferOfMessage(@Param("userId") Long userId);

    // 未完了案件取得（募集案件）
    @Query(value = "SELECT j.id, s.id as subscriber_id, null as offer_id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img, j.job_token, j.work_start_datetime as created FROM subscriber s LEFT JOIN job j ON j.id = s.job_id LEFT JOIN report r ON r.subscriber_id = s.id WHERE s.profile_code = :profileCode AND s.subscriber_status =2 AND r.reporter_type IS NULL AND s.settlement_order_id IS NOT NULL AND j.work_start_datetime < now() ", nativeQuery = true)
    List<JobForTodo> getJobOfReport(@Param("profileCode") String profileCode);
    
    // 未完了案件取得（指名案件）
    @Query(value = "SELECT j.id, null as subscriber_id, o.id as offer_id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img, j.job_token, j.work_start_datetime as created FROM offer o LEFT JOIN job j ON j.id = o.job_id LEFT JOIN report r ON r.offer_id = o.id WHERE o.receiver_id = :userId AND o.status = 10 AND r.reporter_type IS NULL AND o.settlement_order_id IS NOT NULL AND j.work_start_datetime < now() ", nativeQuery = true)
    List<JobForTodo> getOfferOfReport(@Param("userId") Long userId);

    // 新着指名案件取得
    @Query(value = "SELECT j.id, null as subscriber_id, o.id as offer_id, j.job_name, j.job_type, j.offer_type, j.main_img, j.work_prefecture_id, j.recruitment_end_datetime, j.recommend_img, j.job_token, j.work_start_datetime as created FROM offer o INNER JOIN job j ON o.job_id = j.id WHERE o.receiver_id = :userId AND o.status IN(6, 7) AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now()", nativeQuery = true)
    List<JobForTodo> getNewOffer(@Param("userId") Long userId);

}