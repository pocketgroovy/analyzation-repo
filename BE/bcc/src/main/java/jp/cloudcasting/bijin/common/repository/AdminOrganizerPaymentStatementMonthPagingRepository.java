package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.portal.dto.admin.OrganizerPaymentStatementMonthDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminOrganizerPaymentStatementMonthPagingRepository {
	Page<OrganizerPaymentStatementMonthDto> findRecord(Pageable pageable, String keyword, boolean searchName, boolean searchAgencyCode, String sort, String order);
}
