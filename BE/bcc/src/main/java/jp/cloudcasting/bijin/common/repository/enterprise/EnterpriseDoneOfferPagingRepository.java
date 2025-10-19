package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.repository.PagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseDoneOfferDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

/**
 * service ページングリポジトリ
 */
public interface EnterpriseDoneOfferPagingRepository {
	
	Page<EnterpriseDoneOfferDto> getEntryDoneOfferListPage(final String  agencyCode, final Pageable pageable, final String sortColumn, final String filterColumn);
}
