package jp.cloudcasting.bijin.common.repository;

import java.math.BigInteger;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jp.cloudcasting.bijin.portal.dto.IncreaseRemunerationListDto;
import jp.cloudcasting.bijin.portal.dto.model.ModelMessageSearchDto;

/**
 * 増額管理ページングリポジトリ
 * @author maharataisei
 *
 */
public interface IncreaseRemunerationPagingRepository {
	
	Page<IncreaseRemunerationListDto> findByList(List<Byte> paymentTimingList,
			String sortColumn,
			String sortOrder,
			Byte approvalStatus,
			Pageable pageable);

}
