package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.OfferForMultipleMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;


public interface OfferForMultipleMessageRepository extends JpaRepository<OfferForMultipleMessage, Long>, JpaSpecificationExecutor<OfferForMultipleMessage> {

    //offerIdからオファーを取得
    @Query("SELECT o FROM OfferForMultipleMessage o JOIN FETCH o.job JOIN FETCH o.userBySubmitterId JOIN FETCH o.userByReceiverId JOIN FETCH o.modelByReceiverId LEFT JOIN FETCH o.sns WHERE o.id IN (:offerIds)")
    List<OfferForMultipleMessage> findOfferByOfferIds(@Param("offerIds") List<Long> offerIds);

    //jobId&offerIdからオファーを取得
    @Query("SELECT o FROM OfferForMultipleMessage o JOIN FETCH o.job JOIN FETCH o.userBySubmitterId JOIN FETCH o.userByReceiverId JOIN FETCH o.modelByReceiverId LEFT JOIN FETCH o.sns WHERE o.job.id = :jobId AND o.id IN (:offerIds)")
    List<OfferForMultipleMessage> findOfferBatchToMessage(@Param("jobId") long jobId, @Param("offerIds") List<Long> offerIds);

    //JobIdからオファーを取得
    @Query("SELECT o FROM OfferForMultipleMessage o JOIN FETCH o.job JOIN FETCH o.userBySubmitterId JOIN FETCH o.userByReceiverId JOIN FETCH o.modelByReceiverId LEFT JOIN FETCH o.sns WHERE o.job.id = :jobId AND ( o.status = 6 OR o.status = 7 OR o.status = 8 OR  o.status = 9 OR  o.status = 10 ) ")
    List<OfferForMultipleMessage> findOfferByJobId(@Param("jobId") long jobId);

}