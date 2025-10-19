package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;

import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseUpdateInformationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseTags;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseUpdateInformation;
import jp.cloudcasting.bijin.portal.helper.enterprise.EnterpriseUpdateInformationHelper;

/**
 * エンタープライズ用更新情報
 */
public interface EnterpriseUpdateInformationRepository extends JpaRepository<EnterpriseUpdateInformation, Long>, JpaSpecificationExecutor<EnterpriseUpdateInformation> {

    /**
     * 所属コードをもつキャストが新たに起用確定した場合（決済完了）（募集）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.COMPLETE_SETTLEMENT_SUBSCRIBER_SQL, nativeQuery = true)
    List<EnterpriseUpdateInformationDto> getSubscriberCompleteSettlement(@Param("productionIds") List<Long> productionIds, @Param("criteriaDate") String criteriaDate);

    /**
     * 所属コードをもつキャストが新たに起用確定した場合（決済完了）（指名）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.COMPLETE_SETTLEMENT_OFFER_SQL, nativeQuery = true)
    List<EnterpriseUpdateInformation> findOfferCompleteSettlement(@Param("productionIds") List<Long> productionIds, @Param("criteriaDate") String criteriaDate);

    /**
     * 所属コードをもつキャストにメッセージが届いた場合（募集）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.HAS_MESSAGE_SUBSCRIBER, nativeQuery = true)
    List<EnterpriseUpdateInformation> findSubscriberMessage(@Param("productionIds") List<Long> productionIds, @Param("criteriaDate") String criteriaDate);

    /**
     * 所属コードをもつキャストにメッセージが届いた場合（指名）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.HAS_MESSAGE_OFFER, nativeQuery = true)
    List<EnterpriseUpdateInformation> findOfferMessage(@Param("productionIds") List<Long> productionIds, @Param("criteriaDate") String criteriaDate);

    /**
     * 所属コードをもつキャストに指名オファーが届いた場合
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.HAS_OFFER, nativeQuery = true)
    List<EnterpriseUpdateInformation> findOfferToCastInEnterprise(@Param("productionIds") List<Long> productionIds, @Param("criteriaDate") String criteriaDate);

    /**
     * 登録したオファーが承認された場合（募集）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.APPROVAL_SUBSCRIBER, nativeQuery = true)
    List<EnterpriseUpdateInformation> findApprovalSubscriber(@Param("clientId") long clientId, @Param("criteriaDate") String criteriaDate);

    /**
     * 登録したオファーが承認された場合（指名）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.APPROVAL_OFFER, nativeQuery = true)
    List<EnterpriseUpdateInformation> findApprovalOffer(@Param("clientId") long clientId, @Param("criteriaDate") String criteriaDate);

    /**
     * キャストとのメッセージのスレッドにメッセージが届いた場合
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    @Query(value = EnterpriseUpdateInformationHelper.HAS_CAST_MESSAGE, nativeQuery = true)
    List<EnterpriseUpdateInformation> findCastMessage(@Param("agencyCode") String agencyCode, @Param("criteriaDate") String criteriaDate);

}
