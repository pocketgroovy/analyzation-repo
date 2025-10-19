package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Offer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 事務局指名案件管理用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferClientDto {
	private OfferDto offer;
	private ClientDto client;
	private Boolean isBatchTarget;

    public OfferClientDto(Offer offer) {
    	this(new OfferDto(offer),new ClientDto(offer.getJob().getClient()),false);
    }
}
