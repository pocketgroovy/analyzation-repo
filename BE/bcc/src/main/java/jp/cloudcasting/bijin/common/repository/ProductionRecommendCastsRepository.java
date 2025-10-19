package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.RecommendCastDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * production経由のclient用あすすめキャスト取得 テーブルリポジトリ
 */
public interface ProductionRecommendCastsRepository {

	Page<RecommendCastDto> findProductionRecommendCasts(Pageable pageable, String agencyCode);
}
