package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.repository.PagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterprisePossibleOfferDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

/**
 * service 案件ページングリポジトリ
 */
public interface EnterprisePossibleOfferPagingRepository {
	
	Page<EnterprisePossibleOfferDto> getEntryPossibleOfferListPage(final String  agencyCode, final Pageable pageable, final String sortColumn, final List<Integer> prefectureIdList, final List<Integer> offerTypeList, final String filter);
}
