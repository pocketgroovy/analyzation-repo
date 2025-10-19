package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.AllianceOfferType;
import jp.cloudcasting.bijin.portal.dto.CreateAllianceOfferTypeDto;
import lombok.*;

@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminCreateAllianceOfferTypeFrom extends RecordForm<AllianceOfferType, CreateAllianceOfferTypeDto>{

    public AdminCreateAllianceOfferTypeFrom() {
        super(AllianceOfferType.class, CreateAllianceOfferTypeDto.class);
    }

    private Long id;

    private Long allianceId;

    private Long offerTypeId;

}
