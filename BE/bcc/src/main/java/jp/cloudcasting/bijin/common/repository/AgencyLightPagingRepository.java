package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.AgencyLightDto;
import org.springframework.data.domain.Page;

public interface AgencyLightPagingRepository {
    Page<AgencyLightDto> getAgencyLightPage(final String sortColumn, final int pageNumber, final int pageSize, String searchColomn, String searchValue, String order);
}