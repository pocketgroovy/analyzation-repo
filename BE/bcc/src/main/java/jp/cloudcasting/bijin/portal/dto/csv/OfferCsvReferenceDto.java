package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.OfferCsv;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;


@Data
@AllArgsConstructor
@ToString
public class OfferCsvReferenceDto {
    private Long id;
    private String profileCode;
    private Byte status;
    private Integer appearanceFee;

    public OfferCsvReferenceDto(OfferCsv offer) {
        this(
                offer.getId(),
                offer.getProfileCode(),
                offer.getStatus(),
                offer.getAppearanceFee()!=null ? offer.getAppearanceFee() : 0
        );
    }
}
