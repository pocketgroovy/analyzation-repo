package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseEntryCastRecommendSelectDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * service 案件ページングリポジトリ
 */
public interface EnterpriseEntryCastRecommendSelectPagingRepository {
	Page<EnterpriseEntryCastRecommendSelectDto> getEntryCastRecommendSelectListPage(final Long organizerId, final String  agencyCode, final long jobId, final Pageable pageable, final String sortColumn, final String word);
}
