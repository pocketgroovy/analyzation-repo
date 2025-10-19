package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.repository.PagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseEntryCastSelectDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

/**
 * service 案件ページングリポジトリ
 */
public interface EnterpriseEntryCastSelectPagingRepository {
	
	Page<EnterpriseEntryCastSelectDto> getEntryCastSelectListPage(final Long organizerId, final String  agencyCode, final long jobId, final Pageable pageable, final String sortColumn, final String word);
}
