package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.CCOfferType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class CCOfferTypeDto {
    private Long id;
    private Long offerTypeId;

    public CCOfferTypeDto(CCOfferType ccOfferType) {
        this(ccOfferType.getId(), ccOfferType.getOfferTypeId());
    }
}
