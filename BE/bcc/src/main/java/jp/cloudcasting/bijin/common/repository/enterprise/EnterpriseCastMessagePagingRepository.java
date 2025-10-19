package jp.cloudcasting.bijin.common.repository.enterprise;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseMessageListDto;

/**
 * Message テーブルリポジトリ
 */
public interface EnterpriseCastMessagePagingRepository {
	public Page<EnterpriseMessageListDto> findCastMessages(String agencyCode, String word, int refine, int sort,
			Pageable pageable);

	public Page<EnterpriseMessageListDto> findOfferMessageFilterWithSearchType(Long clientId,Byte status,String query
			,String sortColumn,String sortOrder,Pageable pageable, String agencyCode ,byte accountType, Byte searchType);
}
