package jp.cloudcasting.bijin.common.repository;
  
import jp.cloudcasting.bijin.portal.dto.ModelSearchParamDto;
import jp.cloudcasting.bijin.portal.dto.SearchBijinModelDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
 
/**
 * タレント検索 テーブルリポジトリ
 */
public interface UserSearchPagingRepository{

	Page<SearchBijinModelDto> findBijinModelBySearchFilter(ModelSearchParamDto modelSearchParam, Pageable pageable);

	Page<SearchBijinModelDto> findBijinModelBySearchFilterAlliance(ModelSearchParamDto modelSearchParam, Long clientId, Pageable pageable, Byte typeId, Integer showCastOpenProfileFlg);

	Page<SearchBijinModelDto> findAllBijinModelBySearch(ModelSearchParamDto modelSearchParam, Pageable pageable, List<Long> userIds);

	Page<SearchBijinModelDto> findAllBijinModelBySearchAlliance(ModelSearchParamDto modelSearchParam, Long clientId, Pageable pageable, List<Long> userIds, Integer showCastOpenProfileFlg);
}