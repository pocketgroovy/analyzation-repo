package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferSimple;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;

/**
 * offer テーブルリポジトリ
 */
public interface OfferSimpleRepository extends JpaRepository<OfferSimple, Long>, JpaSpecificationExecutor<OfferSimple> {

    /* モデル：履歴画面（リニューアル後） */
    @Query(value = "SELECT id, name, receiver_id, status, work_place, job_id, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, "
            + "reporter_type, job_token, job_type, job_name, main_img, approval_status, recruitment_end_datetime FROM "
            + "(SELECT o.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.main_img, j.approval_status, j.recruitment_end_datetime FROM offer o "
            + "INNER JOIN job j ON j.id=o.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON o.id = r.offer_id WHERE o.receiver_id = :userId AND o.status NOT IN (0,1,5)) A ", nativeQuery = true)
    List<OfferSimple> findOffersHistoryForUser(@Param("userId") long userId);

    /* ステータス:応募中（ 6 or 7 or 9） */
    @Query(value = "SELECT id, name, receiver_id, status, work_place, job_id, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, "
            + "reporter_type, job_token, job_type, job_name, main_img, approval_status, recruitment_end_datetime FROM "
            + "(SELECT o.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.main_img, j.approval_status, j.recruitment_end_datetime FROM offer o "
            + "INNER JOIN job j ON j.id=o.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON o.id = r.offer_id "
            + "WHERE o.receiver_id = :userId AND o.status IN (6,7,9) AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now()) A ", nativeQuery = true)
    List<OfferSimple> findApplyOffersHistoryForUser(@Param("userId") long userId);

    /* ステータス:不合格（2 or 3 or 4） */
    @Query(value = "SELECT id, name, receiver_id, status, work_place, job_id, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, "
            + "reporter_type, job_token, job_type, job_name, main_img, approval_status, recruitment_end_datetime FROM "
            + "(SELECT o.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.main_img, j.approval_status, j.recruitment_end_datetime FROM offer o "
            + "INNER JOIN job j ON j.id=o.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON o.id = r.offer_id WHERE o.receiver_id = :userId AND o.status IN (2,3,4)) A ", nativeQuery = true)
    List<OfferSimple> findFailureOffersHistoryForUser(@Param("userId") long userId);

    /* ステータス:承諾済、合格（8, 10） */
    @Query(value = "SELECT id, name, receiver_id, status, work_place, job_id, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, "
            + "reporter_type, job_token, job_type, job_name, main_img, approval_status, recruitment_end_datetime FROM "
            + "(SELECT o.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.main_img, j.approval_status, j.recruitment_end_datetime FROM offer o "
            + "INNER JOIN job j ON j.id=o.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON o.id = r.offer_id WHERE o.receiver_id = :userId AND o.status IN (8, 10)) A ", nativeQuery = true)
    List<OfferSimple> findPassedOffersHistoryForUser(@Param("userId") long userId);

    /* ステータス:検討中（7 or 9） */
    @Query(value = "SELECT id, name, receiver_id, status, work_place, job_id, register_datetime, settlement_status, settlement_order_id, increase_condition, increase_flag, work_end_datetime, candidate_flag, "
            + "reporter_type, job_token, job_type, job_name, main_img, approval_status, recruitment_end_datetime FROM "
            + "(SELECT o.*, COALESCE(r.reporter_type,0) reporter_type, j.job_token, j.job_type, j.job_name, j.main_img, j.approval_status, j.recruitment_end_datetime FROM offer o "
            + "INNER JOIN job j ON j.id=o.job_id "
            + "LEFT OUTER JOIN ( select * from report where reporter_type<>1 ) r ON o.id = r.offer_id "
            + "WHERE o.receiver_id = :userId AND o.status IN (7,9) AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now()) A ", nativeQuery = true)
    List<OfferSimple> findReviewOffersHistoryForUser(@Param("userId") long userId);

}
