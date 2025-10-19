package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ModelLimitDto;
import jp.cloudcasting.bijin.portal.dto.ModelSearchParamDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Created by k-kato on 2017/08/10.
 */
public interface ModelLimitDtoRepository {
    Page<ModelLimitDto> findByList(ModelSearchParamDto modelSearchParam, List<Integer> prefectureId, String agencyCode, Pageable pageable, boolean isAlliancePage, String subDomain, Integer showCastOpenProfileFlg);
    int getCount(ModelSearchParamDto modelSearchParam, List<Integer> prefectureId, String agencyCode, boolean isAlliancePage, String subDomain, Integer showCastOpenProfileFlg);
    Page<ModelLimitDto> findByCastlist(int minAge, int maxAge, int minHeight, int maxHeight, List<String> genderList, List<Integer> prefectureId, Long tagId,String order,String sortColumn, Pageable pageable);
    List<ModelLimitDto> findByTagId(long tagId, int limit);
}
