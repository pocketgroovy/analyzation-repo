package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.CastDetailAdminDto;
import jp.cloudcasting.bijin.portal.form.admin.AdminCastDetailSearchForm;
import org.springframework.data.domain.Page;

public interface CastDetailAdminDtoRepository {
	Page<CastDetailAdminDto> findByList(int pageNumber, int pageSize, AdminCastDetailSearchForm form);
}