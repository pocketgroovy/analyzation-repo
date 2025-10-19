package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.AllianceOfferType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class CreateAllianceOfferTypeDto {

    private Long id;
    private Long allianceId;
    private Long offerTypeId;

    public CreateAllianceOfferTypeDto(AllianceOfferType allianceOfferType) {
        this(allianceOfferType.getId(), allianceOfferType.getAllianceId(), allianceOfferType.getOfferTypeId());
    }
}
