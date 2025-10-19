package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.portal.dto.enterprise.EnterprisePossibleOfferDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EnterpriseSuggestionOfferPagingRepository {
    Page<EnterprisePossibleOfferDto> getEntrySuggestionOfferListPage(final String  agencyCode, final Pageable pageable, final String sortColumn, final List<Integer> prefectureIdList, final String filter);
}
