package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.OfferType;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.OfferTypeDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;
// hblab add 18/03/2021
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminCreateOfferTypeFrom extends RecordForm<OfferType, OfferTypeDto>{
    public AdminCreateOfferTypeFrom() {
        super(OfferType.class, OfferTypeDto.class);
    }

    private Long id;

    @Length(max = Constants.OfferType.LABEL)
    private String label;

    private Integer value;

    @Length(max = Constants.OfferType.DESCRIPTION)
    private String description;

    @Length(max = Constants.OfferType.TAG_NAME)
    private String tagName;

    private Integer orderNum;

    private Integer status;
}
