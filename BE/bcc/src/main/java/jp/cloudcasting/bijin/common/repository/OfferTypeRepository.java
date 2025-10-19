package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.portal.dto.OfferTypeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface OfferTypeRepository {
    Page<OfferTypeDto> getOfferTypePage(Pageable pageable);
}
