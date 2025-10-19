package jp.cloudcasting.bijin.portal.dto;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

import org.thymeleaf.util.ListUtils;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.OfferModel;
import jp.cloudcasting.bijin.common.entity.OfferTalent;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.portal.util.SubParseUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * オファーモデルDTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferModelDto{
	private long id;
	private Date imageUsageStart;
	private Date imageUsageEnd;
	private String snsUrl;
	private String snsHashtag;
	private String name;
	private long userBySubmitterId;
	private long userByReceiverId;
	private String submitterName;
	private String receiverName;
	private byte status;
	private String statusText; 
	private byte genre;
	private String url; 
	private String workPlace;
	private boolean placeType;
	private String nearestStation;
	private Date workDay1;
	private Date workTime1;
	private Date workDay2;
	private Date workTime2;
	private Date workDay3;
	private Date workTime3;
	private Boolean acceptsSuggestions;
	private String otherConditions;
	private String notes;
	private boolean submitterHasUnread;
	private boolean modelHasUnread;
	private String profileCode;
	private String modelImage;
	private Integer transportationFee;
	private Integer appearanceFee;
	private Byte clientPaymentType;
	private Byte clientAccountType;
	private Byte settlementOrderStatus;


	public OfferModelDto(OfferModel offerModel) {
		this(
			offerModel.getOffer().getId(),
			offerModel.getImageUsageStart(),
			offerModel.getImageUsageEnd(), 
			offerModel.getSnsUrl(),
			offerModel.getSnsHashtag(),
			offerModel.getOffer().getName(),
			offerModel.getOffer().getUserBySubmitterId().getId(),
			offerModel.getOffer().getUserByReceiverId().getId(),
			offerModel.getOffer().getUserBySubmitterId().getName(),
			offerModel.getOffer().getUserByReceiverId().getName(),
			offerModel.getOffer().getStatus(), 
			offerModel.getOffer().getStatusText(),
			offerModel.getOffer().getGenre(),
			offerModel.getOffer().getUrl(),
			offerModel.getOffer().getWorkPlace(),
			offerModel.getOffer().isPlaceType(),
			offerModel.getOffer().getNearestStation(),
			offerModel.getOffer().getWorkDay1(),
			offerModel.getOffer().getWorkTime1(),
			offerModel.getOffer().getWorkDay2(),
			offerModel.getOffer().getWorkTime2(),
			offerModel.getOffer().getWorkDay3(),
			offerModel.getOffer().getWorkTime3(), 		
			offerModel.getOffer().getAcceptsSuggestions(),
			offerModel.getOffer().getOtherConditions(), 
			offerModel.getOffer().getNotes(),
			MessageListDto.hasUnreadOfferMessages(offerModel.getOffer().getMessages(), MessageListDto.USERTYPE_CLIENT),
			MessageListDto.hasUnreadOfferMessages(offerModel.getOffer().getMessages(), MessageListDto.USERTYPE_MODEL),
			offerModel.getOffer().getUserByReceiverId().getModels().iterator().next().getProfileCode(),
			offerModel.getOffer().getUserByReceiverId().getModels().iterator().next().getBmsImageHash1(),
			offerModel.getTransportationFee(),
			offerModel.getAppearanceFee(),
			offerModel.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offerModel.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement().getPaymentType() : null,
			offerModel.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offerModel.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType() : null,
			offerModel.getOffer().getSettlementOrder() != null ? offerModel.getOffer().getSettlementOrder().getStatus() : null
		);
	}
}
