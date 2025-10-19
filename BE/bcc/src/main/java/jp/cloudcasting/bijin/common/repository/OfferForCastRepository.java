package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferForCast;
import jp.cloudcasting.bijin.common.entity.OfferLight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * offer テーブルリポジトリ
 */
public interface OfferForCastRepository extends JpaRepository<OfferForCast, Long>, JpaSpecificationExecutor<OfferForCast> {

    /**
     * 応募中のオファーを取得
     * モデルIDが一致しているステータスが応募中（6,7,8,9）のオファーのリスト
     * @param userId
     * @return
     */
    @Query(value="SELECT o.id, j.id as job_id, j.job_name, j.job_token, j.job_type, j.offer_type, j.work_prefecture_id, j.main_img, j.recruitment_end_datetime, o.status, j.work_start_datetime, j.job_catch_copy, j.appearance_fee FROM offer o INNER JOIN job j ON o.job_id = j.id WHERE o.receiver_id = :userId AND o.status IN (6,7,8,9) AND j.recruitment_start_datetime <= now() AND j.recruitment_end_datetime >= now()", nativeQuery = true)
    List<OfferForCast> findJobs(@Param("userId") long userId);

    /**
     * 「OfferId」「ReceiverId」が一致するオファーの取得
     * @param offerId
     * @param receiverId
     * @return true/false
     */
    @Query(value="SELECT o.id, j.id as job_id, j.job_name, j.job_token, j.job_type, j.offer_type, j.work_prefecture_id, j.main_img, j.recruitment_end_datetime, o.status, j.work_start_datetime, j.job_catch_copy, j.appearance_fee FROM offer o INNER JOIN job j ON o.job_id = j.id WHERE o.id = :offerId AND o.receiver_id = :receiverId", nativeQuery = true)
    OfferForCast findOfferForReject(@Param("offerId") long offerId ,@Param("receiverId") long receiverId);

}
