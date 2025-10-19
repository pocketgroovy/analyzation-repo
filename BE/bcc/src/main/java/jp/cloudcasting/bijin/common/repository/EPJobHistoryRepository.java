package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.EPJobHistoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Enterprise job history repository
 * @author HoaDD
 *
 */
public interface EPJobHistoryRepository {
    Page<EPJobHistoryDto> getEPJobHistory(Long epUserId, String jobType, String searchStatus, Pageable pageable);
}