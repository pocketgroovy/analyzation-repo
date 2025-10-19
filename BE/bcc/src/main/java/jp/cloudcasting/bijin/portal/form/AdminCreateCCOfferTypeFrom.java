package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.CCOfferType;
import jp.cloudcasting.bijin.portal.dto.CCOfferTypeDto;
import lombok.*;

@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminCreateCCOfferTypeFrom extends RecordForm<CCOfferType, CCOfferTypeDto>{

    public AdminCreateCCOfferTypeFrom() {
        super(CCOfferType.class, CCOfferTypeDto.class);
    }

    private Long id;

    private Long offerTypeId;

}
