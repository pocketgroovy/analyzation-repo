package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.OfferItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

/**
 * offerItem テーブルリポジトリ
 */
public interface OfferItemRepository extends JpaRepository<OfferItem, Long>, JpaSpecificationExecutor<OfferItem> {
	OfferItem findOneByJobId(Long jobId);
	
	// オファーIDに紐づく最新のメッセージを取得
    @Query(value = "SELECT * FROM offer_item WHERE job_id = :jobId", nativeQuery = true)
    OfferItem findOfferItemByJobId(@Param("jobId") long jobId);

    /* 削除対象OfferItemを削除 */
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = "DELETE oi FROM offer_item oi inner join "
            + "(SELECT id FROM job WHERE approval_status=0 AND register_datetime < DATE_FORMAT(now() - interval 90 day,'%Y%m%d')) j "
            + "on j.id = oi.job_id"
            , nativeQuery = true)
    void deletePastOfferItem();

}
