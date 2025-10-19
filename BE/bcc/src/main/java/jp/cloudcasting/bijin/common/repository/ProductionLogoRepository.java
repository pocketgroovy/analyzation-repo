package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.ProductionLogoDto;

public interface ProductionLogoRepository {
    ProductionLogoDto findProductionLogoByOrganizerId(long organizerId);
}
