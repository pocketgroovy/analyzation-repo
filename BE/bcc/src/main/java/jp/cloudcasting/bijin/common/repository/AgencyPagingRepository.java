package jp.cloudcasting.bijin.common.repository;

import org.springframework.data.domain.Page;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.portal.dto.AgencyDto;

public interface AgencyPagingRepository extends PagingRepository<Agency> {
    Page<AgencyDto> getAgencyPage(final String sortColumn,final int pageNumber, final int pageSize, String searchColomn,String searchValue,String order);
}