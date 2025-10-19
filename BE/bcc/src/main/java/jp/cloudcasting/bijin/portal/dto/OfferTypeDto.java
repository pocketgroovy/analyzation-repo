package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.OfferType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class OfferTypeDto {
    private Long id;
    private String label;
    private Integer value;
    private String description;
    private String tagName;
    private Integer orderNum;
    private Integer status;

    public OfferTypeDto (OfferType offerType){
        this(offerType.getId()
                ,offerType.getLabel()
                ,offerType.getValue()
                ,offerType.getDescription()
                ,offerType.getTagName()
                ,offerType.getOrderNum()
                ,offerType.getStatus());
    }
}
