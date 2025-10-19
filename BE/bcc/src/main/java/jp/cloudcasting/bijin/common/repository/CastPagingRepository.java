package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.CastAgentManagementDto;
import jp.cloudcasting.bijin.portal.dto.CastManagementDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * キャスト検索 テーブルリポジトリ
 */
public interface CastPagingRepository {

	//キャストの管理者用の検索
	Page<CastManagementDto> castManagementFilter(
			String name,
			String profileCode,
			Integer minHeight,
			Integer maxHeight,
			String order,
			String sortColumn,
			Long organizerId,
			String agencyCode,
			Pageable pageable);

	//キャストの管理者用の検索
	Page<CastAgentManagementDto> castAgentManagementFilter(
			String name,
			String profileCode,
			Integer minHeight,
			Integer maxHeight,
			String order,
			String sortColumn,
			Long organizerId,
			String agencyCode,
			Pageable pageable);
}