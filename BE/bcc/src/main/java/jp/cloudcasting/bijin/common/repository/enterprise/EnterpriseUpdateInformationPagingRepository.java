package jp.cloudcasting.bijin.common.repository.enterprise;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseUpdateInformationDto;

/**
 * Message テーブルリポジトリ
 */
public interface EnterpriseUpdateInformationPagingRepository {
	public Page<EnterpriseUpdateInformationDto> findUpdateInformation(String agencyCode, int offset, int size);
}
