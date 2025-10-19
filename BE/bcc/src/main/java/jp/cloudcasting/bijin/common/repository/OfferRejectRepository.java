package jp.cloudcasting.bijin.common.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;

import jp.cloudcasting.bijin.common.entity.OfferReject;
import jp.cloudcasting.bijin.portal.dto.OfferRejectForDisplayDto;

/* 指名案件　拒否情報レポジトリ */
public interface OfferRejectRepository extends JpaRepository<OfferReject, Long>, JpaSpecificationExecutor<OfferReject> {

    /* 対象OfferIdの指名案件拒否情報取得 */
    @Query(value="SELECT ofr.offer_id, ofr.reject_type, ofr.free_text, ofr.re_offer_reject_flg, ofr.preferred_date1, ofr.preferred_time_type1, ofr.preferred_date2, ofr.preferred_time_type2, ofr.schedule_undecided_flg, ofr.lowest_amount, ofr.contract_period_flg, ofr.contract_content_flg, ofr.work_area_flg, ofr.other_flg, ofr.contract_expiration_date, ofr.client_notification_flg, ofr.created From offer_reject ofr INNER JOIN offer o ON ofr.offer_id = o.id WHERE ofr.offer_id = :offerId AND ( o.status = 2 OR o.status = 3 )", nativeQuery = true)
    OfferReject findOfferRejectByOfferId(@Param("offerId") long offerId);

    /* 対象JobIdの指名案件拒否情報リスト取得 */
    @Query(value="SELECT ofr.offer_id, ofr.reject_type, ofr.free_text, ofr.re_offer_reject_flg, ofr.preferred_date1, ofr.preferred_time_type1, ofr.preferred_date2, ofr.preferred_time_type2, ofr.schedule_undecided_flg, ofr.lowest_amount, ofr.contract_period_flg, ofr.contract_content_flg, ofr.work_area_flg, ofr.other_flg, ofr.contract_expiration_date, ofr.client_notification_flg, ofr.created From offer_reject ofr INNER JOIN offer o ON ofr.offer_id = o.id WHERE o.job_id = :jobId AND ( o.status = 2 OR o.status = 3 )", nativeQuery = true)
    List<OfferReject> findOfferRejectListByJobId(@Param("jobId") long jobId);

    /* 対象OfferIdの指名案件のクライアント通知フラグをOffに更新 */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "UPDATE offer_reject ofr INNER JOIN offer o ON ofr.offer_id = o.id SET ofr.client_notification_flg=0 WHERE ofr.offer_id = :offerId AND o.submitter_id = :submitterId", nativeQuery = true)
    void disableClientNotificationFlgByOfferId(@Param("offerId") long offerId, @Param("submitterId") long submitterId);

}
