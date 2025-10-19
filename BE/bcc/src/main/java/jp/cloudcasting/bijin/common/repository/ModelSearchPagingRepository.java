package jp.cloudcasting.bijin.common.repository;
  
import jp.cloudcasting.bijin.portal.form.admin.AdminCastModelListSearchForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jp.cloudcasting.bijin.portal.dto.PrivateModelProfileDto;
 
/**
 * モデル検索 テーブルリポジトリ
 */
public interface ModelSearchPagingRepository {
	
	Page<PrivateModelProfileDto> findModelBySearchFilter(
			AdminCastModelListSearchForm params,
			Pageable pageable
        );
}