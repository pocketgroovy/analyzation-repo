package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.OfferRecommendListDto;
import jp.cloudcasting.bijin.portal.dto.CastRecommendsDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CastRecommendsDtoRepository {
    List<CastRecommendsDto> getCastRecommendListByJobIdAndStatus(long jobId, Integer status);

    Page<OfferRecommendListDto> getOfferRecommendList(Pageable pageable);
}
