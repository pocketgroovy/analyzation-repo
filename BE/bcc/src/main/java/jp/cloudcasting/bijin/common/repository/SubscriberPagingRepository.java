package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.dto.SubscriberDto;

import jp.cloudcasting.bijin.portal.dto.SubscriberLimitDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * service 案件ページングリポジトリ
 */
public interface SubscriberPagingRepository extends PagingRepository<Subscriber> {
    Page<Subscriber> getModelHistory(String profileCode, List<String> sort, Sort.Direction direction, Pageable pageable);
    Page<Subscriber> getSettlementCast(final long settlementOrderId,final byte status,final int pageNumber, final int pageSize);
    Page<SubscriberDto> getCastsBySettlement(final long settlementOrderId,final byte status,final int pageNumber, final int pageSize, final String subscriberName);
    Page<SubscriberLimitDto> getCastsBySettlementForClient(final long settlementOrderId,final byte status,final int pageNumber, final int pageSize, final String subscriberName);
    
    Page<SubscriberDto> getSubscriberPageByJob(final long jobId,final String sortColumn,final int pageNumber, final int pageSize, final String order,String agencyCode);
    Page<SubscriberDto> getSubscriberPageWithModel(final Integer subscriberStatus,final Byte messageFlg,final String jobName,final String castName,final String sortColumn
    		, String order,final int pageNumber, final int pageSize);
	Page<SubscriberDto> getCastByJob(final long jobId,final String sortColumn,final int pageNumber
			, final int pageSize,final String sortOrder,final String agencyCode,final String subscriberName);
    Page<SubscriberLimitDto> getCastLimitByJob(final long jobId, final String sortColumn, final int pageNumber
            , final int pageSize, final String sortOrder, final String agencyCode, final String subscriberName);
    
    // 指定案件の応募者リストを指定条件で取得
    Page<SubscriberLimitDto> getSubscribersOfJob(final long jobId, final String search, final String sortColumn, final String sortOrder);

    Page<SubscriberLimitDto> getCastNotLimitByJob(long jobId, String sortColumn, String sortOrder, String agencyCode, String subscriberName);
}