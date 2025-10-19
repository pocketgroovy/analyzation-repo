package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.OfferItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 案件(契約に関する詳細の項目)
 */
@Data
@AllArgsConstructor
@ToString
public class OfferItemDto {
    private Byte imageUsageNoLimit;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private Boolean acceptsSuggestions;
    private String contentionScope;
    private Date contentionStart;
    private Date contentionEnd;
    private Date informationRelease;
    private String informationPlace;
    private Byte snsUsage;
    private String snsUrl;

    private Integer snsPostCount;
    private Byte snsPostCondition;
    private String snsPostConditionDetail;
    private String copyrightedMatterialPlaceDetail;
    private Byte copyrightedMatterialLimit;
    //Hblab 20210225 add new field
    private Byte auditionFlag;
    private Byte auditionExternalLinkFlag;

    public OfferItemDto(OfferItem offerItem) {
        this(
                offerItem.getImageUsageNoLimit(),
                offerItem.getImageUsageStart(),
                offerItem.getImageUsageEnd(),
                offerItem.getAcceptsSuggestions(),
                offerItem.getContentionScope(),
                offerItem.getContentionStart(),
                offerItem.getContentionEnd(),
                offerItem.getInformationRelease(),
                offerItem.getInformationPlace(),
                offerItem.getSnsUsage(),
                offerItem.getSnsUrl(),
                offerItem.getSnsPostCount(),
                offerItem.getSnsPostCondition(),
                offerItem.getSnsPostConditionDetail(),
                offerItem.getCopyrightedMatterialPlaceDetail(),
                offerItem.getCopyrightedMatterialLimit(),
                offerItem.getAuditionFlag(),
                offerItem.getAuditionExternalLinkFlag()
        );
    }
}
