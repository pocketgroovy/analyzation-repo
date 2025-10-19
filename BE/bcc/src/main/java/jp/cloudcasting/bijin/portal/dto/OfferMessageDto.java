package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;

import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * メッセージ DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferMessageDto {
	private Long id;
    private long senderId;
    private byte senderType;
    private Date senderDatetime;
    private long receiverId;
    private byte receiverType;
    private String message;
    private boolean readFlg;    
	private long offerId;
    private long userBySubmitterId;
    private long userByReceiverId;
    private byte status;
    private String statusText; 
    private byte genre;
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
	
	public OfferMessageDto(Message message) {
		
		this(
				message.getId(),
				message.getSenderId(),
				message.getSenderType(),
				message.getSenderDatetime(),
				message.getReceiverId(),
				message.getReceiverType(),
				message.getMessage(),
				message.isReadFlg(),
				message.getOffer().getId(),
				message.getOffer().getUserBySubmitterId().getId(),
				message.getOffer().getUserByReceiverId().getId(),
				message.getOffer().getStatus(), 
				message.getOffer().getStatusText(),
				message.getOffer().getGenre(),
				message.getOffer().getWorkPlace(),
				message.getOffer().isPlaceType(),
				message.getOffer().getNearestStation(),
				message.getOffer().getWorkDay1(),
				message.getOffer().getWorkTime1(),
				message.getOffer().getWorkDay2(),
				message.getOffer().getWorkTime2(),
				message.getOffer().getWorkDay3(),
				message.getOffer().getWorkTime3(),       		
				message.getOffer().getAcceptsSuggestions(),
				message.getOffer().getOtherConditions(), 
				message.getOffer().getNotes()    				
		);
		
	}
	
}