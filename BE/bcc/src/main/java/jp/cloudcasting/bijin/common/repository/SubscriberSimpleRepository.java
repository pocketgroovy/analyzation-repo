package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.SubscriberSimple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;

/**
 * subscriber テーブルリポジトリ
 */
public interface SubscriberSimpleRepository extends JpaRepository<SubscriberSimple, Long>, JpaSpecificationExecutor<SubscriberSimple>{

    /* モデル：履歴画面（すべて） */
    @Query(value = "SELECT id, job_id, profile_code, model_id, subscriber_status, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, reporter_type, "
            + "job_token, job_type, job_name, approval_status, applicant_count, client_name, main_img, appearance_fee, work_prefecture_id, recruitment_end_datetime FROM "
            + "(SELECT s.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.approval_status, j.applicant_count, j.client_name, j.main_img, j.appearance_fee, j.work_prefecture_id, j.recruitment_end_datetime FROM subscriber s "
            + "INNER JOIN job j ON j.id=s.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON r.subscriber_id = s.id WHERE s.profile_code = :profileCode) A ", nativeQuery = true)
    List<SubscriberSimple> findAllSubscriberModel(@Param("profileCode") String profileCode);

    /* ステータス:応募中（0 or 3） */
    @Query(value = "SELECT id, job_id, profile_code, model_id, subscriber_status, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, reporter_type, "
            + "job_token, job_type, job_name, approval_status, applicant_count, client_name, main_img, appearance_fee, work_prefecture_id, recruitment_end_datetime FROM "
            + "(SELECT s.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.approval_status, j.applicant_count, j.client_name, j.main_img, j.appearance_fee, j.work_prefecture_id, j.recruitment_end_datetime FROM subscriber s "
            + "INNER JOIN job j ON j.id=s.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON r.subscriber_id = s.id "
            + "WHERE s.profile_code = :profileCode AND s.subscriber_status IN (0,3)) A ", nativeQuery = true)
    List<SubscriberSimple> findApplySubscriberModel(@Param("profileCode") String profileCode);

    /* ステータス:不合格（1 or 4） */
    @Query(value = "SELECT id, job_id, profile_code, model_id, subscriber_status, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, reporter_type, "
            + "job_token, job_type, job_name, approval_status, applicant_count, client_name, main_img, appearance_fee, work_prefecture_id, recruitment_end_datetime FROM "
            + "(SELECT s.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.approval_status, j.applicant_count, j.client_name, j.main_img, j.appearance_fee, j.work_prefecture_id, j.recruitment_end_datetime FROM subscriber s "
            + "INNER JOIN job j ON j.id=s.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON r.subscriber_id = s.id "
            + "WHERE s.profile_code = :profileCode AND s.subscriber_status IN (1,4)) A ", nativeQuery = true)
    List<SubscriberSimple> findFailureSubscriberModel(@Param("profileCode") String profileCode);

    /* ステータス:指定 */
    @Query(value = "SELECT id, job_id, profile_code, model_id, subscriber_status, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, reporter_type, "
            + "job_token, job_type, job_name, approval_status, applicant_count, client_name, main_img, appearance_fee, work_prefecture_id, recruitment_end_datetime FROM "
            + "(SELECT s.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.approval_status, j.applicant_count, j.client_name, j.main_img, j.appearance_fee, j.work_prefecture_id, j.recruitment_end_datetime FROM subscriber s "
            + "INNER JOIN job j ON j.id=s.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON r.subscriber_id = s.id "
            + "WHERE s.profile_code = :profileCode AND s.subscriber_status = :status) A ", nativeQuery = true)
    List<SubscriberSimple> findPointSubscriberModel(@Param("profileCode") String profileCode, @Param("status") byte status);

}