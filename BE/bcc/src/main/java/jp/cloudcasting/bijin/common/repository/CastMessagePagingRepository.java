package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ListLittleMessageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jp.cloudcasting.bijin.portal.dto.MessageListDto;

/**
 * Message テーブルリポジトリ
 */
public interface CastMessagePagingRepository {
	public Page<MessageListDto> findCastMessageFilter(Long clientId, Byte status, String jobName, String castName, Long jobId, String profileCode
			, String sortColumn, String sortOrder, Pageable pageable, String agencyCode, byte accountType, Integer clientTypeId, Integer typeCheckId);

	public Page<MessageListDto> findCastMessageFilterWithSearchType(Long clientId, Byte status, String jobName, String castName, Long jobId, String profileCode
			, String sortColumn, String sortOrder, Pageable pageable, String agencyCode, byte accountType, Byte searchType, Integer clientTypeId, Integer typeCheckId);

	public Page<ListLittleMessageDto> findCientMessageFilterWithSearchType(Long clientId, Byte status, String jobName, String castName, Long jobId, String profileCode
			, String sortColumn, String sortOrder, Pageable pageable, String agencyCode, byte accountType, Byte searchType, Integer clientTypeId);
}
