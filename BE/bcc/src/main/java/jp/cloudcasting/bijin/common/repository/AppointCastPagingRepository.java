package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.SubscriberLimitManageDto;
import jp.cloudcasting.bijin.portal.dto.SubscriberManageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AppointCastPagingRepository {
	public Page<SubscriberManageDto> findAppointCastFilter(final Long organizerId,final String agencyCode
			,final String jobName,final String clientName,final String castName
			,final String sortColumn,final String sortOrder,Pageable pageable);

	public Page<SubscriberLimitManageDto> findAppointCastLimitFilter(final Long organizerId, final String agencyCode
			, final String jobName, final String clientName, final String castName
			, final String sortColumn, final String sortOrder, Pageable pageable);

	public int numAppointCast(final Long organizerId,final String agencyCode);
}