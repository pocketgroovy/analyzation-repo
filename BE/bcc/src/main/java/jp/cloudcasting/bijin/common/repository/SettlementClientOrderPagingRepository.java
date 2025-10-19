package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.SettlementClientOrderDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface SettlementClientOrderPagingRepository {
	Page<SettlementClientOrderDto> findSettlementClientOrderFilter(Integer settlementType,Integer settlementStatus,Long userId
			,Byte stauts,Byte accountType,String sortColumn,String sortOrder,Pageable pageable);

	/**
	 * Get job completion report status.
	 *
	 * @param jobIdListForSubscriber
	 * @param jobIdListForOffer
	 * @return map job id and complete status
	 */
	Map<Long, Boolean> findSettlementCompleteStatus(List<Long> jobIdListForSubscriber, List<Long> jobIdListForOffer);
}
