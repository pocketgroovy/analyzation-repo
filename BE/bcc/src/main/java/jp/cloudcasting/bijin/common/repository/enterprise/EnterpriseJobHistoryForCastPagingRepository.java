package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseJobHistoryForCastDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * テーブルリポジトリ
 */
public interface EnterpriseJobHistoryForCastPagingRepository {

    Page<EnterpriseJobHistoryForCastDto> getJobHistoryPage(Pageable pageable, long userId, int sort);

}