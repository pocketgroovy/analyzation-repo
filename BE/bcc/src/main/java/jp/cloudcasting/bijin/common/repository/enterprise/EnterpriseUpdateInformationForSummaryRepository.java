package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseUpdateInformationDto;

import java.util.List;

/**
 * Message テーブルリポジトリ
 */
public interface EnterpriseUpdateInformationForSummaryRepository {

    boolean existsSummary(EnterpriseUpdateInformationDto summary);

    /**
     * 所属コードをもつキャストが新たに起用確定した場合（決済完了）（募集）
     *
     * @param productionIds
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findSubscriberCompleteSettlement(List<Long> productionIds, String criteriaDate);

    /**
     * 所属コードをもつキャストが新たに起用確定した場合（決済完了）（指名）
     *
     * @param productionIds
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findOfferCompleteSettlement(List<Long> productionIds, String criteriaDate);

    /**
     * 所属コードをもつキャストにメッセージが届いた場合（募集）
     *
     * @param productionIds
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findSubscriberMessage(List<Long> productionIds, String criteriaDate);

    /**
     * 所属コードをもつキャストにメッセージが届いた場合（指名）
     *
     * @param productionIds
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findOfferMessage(List<Long> productionIds, String criteriaDate);

    /**
     * 所属コードをもつキャストに指名オファーが届いた場合
     *
     * @param productionIds
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findOfferToCastInEnterprise(List<Long> productionIds, String criteriaDate, String criteriaEndDate);

    /**
     * 登録したオファーが承認された場合（募集）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findApprovalSubscriber(List<Long> clientIds, String criteriaDate);

    /**
     * 登録したオファーが承認された場合（指名）
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findApprovalOffer(List<Long> clientIds, String criteriaDate);

    /**
     * キャストとのメッセージのスレッドにメッセージが届いた場合
     *
     * @param agencyCode
     * @param criteriaDate
     * @return
     */
    List<EnterpriseUpdateInformationDto> findCastMessage(List<String> agencyCodes, String criteriaDate);

}
