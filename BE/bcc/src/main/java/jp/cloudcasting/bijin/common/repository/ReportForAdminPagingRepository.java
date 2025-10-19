package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ReportForAdminDto;
import org.springframework.data.domain.Page;

public interface ReportForAdminPagingRepository {
    Page<ReportForAdminDto> getReports(
            final int pageNumber,
            final int pageSize,
            final boolean jobName,
            final boolean profileCode,
            final boolean jobId,
            final boolean clientId,
            final String searchValue,
            final String sortColumn,
            String order
    );
}