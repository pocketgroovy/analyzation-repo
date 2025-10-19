package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Offer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * プロダクション指名案件管理用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferClientForOrganizerDto {
	private MessageListDto offer;
	private String clientName;
    private CastManagementDto cast;

    public OfferClientForOrganizerDto(Offer offer) {
    	this(
    	        new MessageListDto(offer),
    	        offer.getJob().getClient().getUser().getName(),
                new CastManagementDto(offer.getTalent())
    	    );
    }
}
