package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ClientReportSearchDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface ClientReportSearchPagingRepotory {

    Page<ClientReportSearchDto> findBySearchFilter(
            boolean jobName,
            boolean jobId,
            boolean clientId,
            String searchValue,
            Pageable pageable,
            String sortColumn,
            String order
    );

    List<ClientReportSearchDto> findByList();
}
