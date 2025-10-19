package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastAgentManagementDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastManagementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * キャスト検索 テーブルリポジトリ
 */
public interface EnterpriseCastPagingRepository {

	//キャストの管理者用の検索
	Page<EnterpriseCastManagementDto> castManagementFilter(
            String name,
            String profileCode,
			Integer tagId,
            Integer minHeight,
            Integer maxHeight,
            String order,
            String sortColumn,
            String query,
            Long organizerId,
            String agencyCode,
            Pageable pageable,
            byte entry
	);

	//キャストの管理者用の検索
	Page<EnterpriseCastAgentManagementDto> castAgentManagementFilter(
            String name,
            String profileCode,
			Integer tagId,
            Integer minHeight,
            Integer maxHeight,
            String order,
            String sortColumn,
            String query,
            Long organizerId,
            String agencyCode,
            Pageable pageable
	);
}