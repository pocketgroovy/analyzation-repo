package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.MyNumber;
import jp.cloudcasting.bijin.portal.dto.AgencyDto;
import jp.cloudcasting.bijin.portal.dto.MyNumberDto;
import org.springframework.data.domain.Page;

public interface MyNumberPagingRepository {
    Page<MyNumberDto> findMyNumberPage(final int pageNumber, final int pageSize, String searchColumn, String searchValue, final String sortColumn, String order);
}