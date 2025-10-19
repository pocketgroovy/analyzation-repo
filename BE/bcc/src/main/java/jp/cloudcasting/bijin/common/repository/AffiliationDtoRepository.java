package jp.cloudcasting.bijin.common.repository;

import java.util.List;

import jp.cloudcasting.bijin.portal.dto.AffiliationDto;

public interface AffiliationDtoRepository {
    List<AffiliationDto> findAllAffiliation();
}
