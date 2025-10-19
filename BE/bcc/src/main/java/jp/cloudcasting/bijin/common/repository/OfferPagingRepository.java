package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.SubscriberLimitDto;

import java.util.List;

import org.springframework.data.domain.Page;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.portal.dto.SubscriberDto;
import jp.cloudcasting.bijin.portal.dto.OfferClientDto;
import jp.cloudcasting.bijin.portal.dto.OfferClientForOrganizerDto;

public interface OfferPagingRepository extends PagingRepository<Offer> {
	Page<Offer> getSettlementCast(final long settlementOrderId,final byte status,final int pageNumber, final int pageSize);
	Page<SubscriberDto> getCastsBySettlement(final long settlementOrderId,final byte status,final int pageNumber, final int pageSize, final String subscriberName);
	Page<SubscriberDto> getSubscriberPageByJob(final long jobId,final String sortColumn,final int pageNumber, final int pageSize, String order,String agencyCode);
    Page<SubscriberLimitDto> getCastsBySettlementForClient(final long settlementOrderId,final byte status,final int pageNumber, final int pageSize, final String subscriberName);
	Page<OfferClientDto> getAdminOffer(final Byte requestNum,final String clientName,String kanaClientName, String castName
			,String jobId, String jobName, String sortColumn,String order ,final int pageNumber, final int pageSize);

	/**
	 * 下書き案件
	 * @param requestNum
	 * @param clientName
	 * @param kanaClientName
	 * @param castName
	 * @param jobId
	 * @param sortColumn
	 * @param order
	 * @param pageNumber
	 * @param pageSize
	 * @return
	 */
	Page<OfferClientDto> getAdminDraftOffer(final Byte requestNum,final String clientName,String kanaClientName, String castName
			,String jobId,String sortColumn,String order ,final int pageNumber, final int pageSize);

	Page<OfferClientForOrganizerDto> getOrganizerOffer(final Byte requestNum,final String clientName, String castName,String jobName,String agencyCode,Long organizerId
            ,String sortColumn,String order ,final int pageNumber, final int pageSize);
	Page<SubscriberDto> getCastByJob(final long jobId,final String sortColumn,final int pageNumber, final int pageSize
			,final String sortOrder,final String agencyCode, final String subscriberName);
	Page<SubscriberLimitDto> getCastLimitByJob(final long jobId, final String sortColumn, final int pageNumber, final int pageSize
			, final String sortOrder, final String agencyCode, String subscriberName);
	// 指定案件の指名者リストを指定条件で取得
	Page<SubscriberLimitDto> getSubscribersOfJob(final long jobId, final String search, final String sortColumn, final String sortOrder);

	Page<SubscriberLimitDto> getCastNotLimitByJob(long jobId, String sortColumn, String sortOrder, String agencyCode, String subscriberName);
}
