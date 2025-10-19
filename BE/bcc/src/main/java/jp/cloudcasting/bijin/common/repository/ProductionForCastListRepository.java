package jp.cloudcasting.bijin.common.repository;

import java.util.Collection;
import java.util.List;

import jp.cloudcasting.bijin.portal.dto.ProductionForCastListDto;

public interface ProductionForCastListRepository {

	public List<ProductionForCastListDto> getProductionForCastList(String q);
}