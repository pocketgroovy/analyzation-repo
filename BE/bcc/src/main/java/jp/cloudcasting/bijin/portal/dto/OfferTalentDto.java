package jp.cloudcasting.bijin.portal.dto;

import java.math.BigInteger;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.thymeleaf.util.ListUtils;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.OfferTalent;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.portal.util.SubParseUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * オファータレント DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferTalentDto{	
    private long id;
    private String eventTitle;
    private String sponsor;
    private String target;
    private Byte capacity;
    private Integer budget;
    private String service;
	private String serviceUrl;
    private Byte createOption;
    private String talentSnsUrl;
    private String talentSnsHashtag;
    private String name;
    private long userBySubmitterId;
    private long userByReceiverId;
    private String submitterName;
	private String receiverName;
	private byte receiverType;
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
    private String talentImage;
    private boolean submitterHasUnread;
	private boolean talentHasUnread;
	private Integer talentAppearanceFee;	
	private Byte clientPaymentType;
	private Byte clientAccountType;
	private Byte settlementOrderStatus;
//	
//	private String image1;
//    private String occupation;
//    private Date birthdate;
//    private String roots;
//    private String blogUrl;
//    private String twitterUrl;
//    private String instagramUrl;
//    private String profile;
//    private Integer price;
//    List<GenretagDto> genretags;

    public OfferTalentDto(OfferTalent offerTalent) {
        this(
        		offerTalent.getOffer().getId(),
        		offerTalent.getEventTitle(),
        		offerTalent.getSponsor(), 
        		offerTalent.getTarget(),
        		offerTalent.getCapacity(),
        		offerTalent.getBudget(),
        		offerTalent.getService(),
        		offerTalent.getServiceUrl(),
        		offerTalent.getCreateOption(),
        		offerTalent.getSnsUrl(),
        		offerTalent.getSnsHashtag(),
        		offerTalent.getOffer().getName(),
        		offerTalent.getOffer().getUserBySubmitterId().getId(),
        		offerTalent.getOffer().getUserByReceiverId().getId(),
        		offerTalent.getOffer().getUserBySubmitterId().getName(),
        		offerTalent.getOffer().getUserByReceiverId().getName(),
        		offerTalent.getOffer().getUserByReceiverId().getTypeId(),
        		offerTalent.getOffer().getStatus(), 
        		offerTalent.getOffer().getStatusText(),
        		offerTalent.getOffer().getGenre(),
        		offerTalent.getOffer().getUrl(),
        		offerTalent.getOffer().getWorkPlace(),
        		offerTalent.getOffer().isPlaceType(),
        		offerTalent.getOffer().getNearestStation(),
        		offerTalent.getOffer().getWorkDay1(),
        		offerTalent.getOffer().getWorkTime1(),
        		offerTalent.getOffer().getWorkDay2(),
        		offerTalent.getOffer().getWorkTime2(),
        		offerTalent.getOffer().getWorkDay3(),
        		offerTalent.getOffer().getWorkTime3(),       		
        		offerTalent.getOffer().getAcceptsSuggestions(),
        		offerTalent.getOffer().getOtherConditions(), 
        		offerTalent.getOffer().getNotes(),
        		offerTalent.getOffer().getUserByReceiverId().getModels().iterator().next().getBmsImageHash1(),
        		MessageListDto.hasUnreadOfferMessages(offerTalent.getOffer().getMessages(), MessageListDto.USERTYPE_CLIENT),
    			MessageListDto.talentHasUnreadMessages(offerTalent.getOffer().getMessages(), MessageListDto.USERTYPE_TALENT),
    			offerTalent.getTalentAppearanceFee(),
    			offerTalent.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offerTalent.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement().getPaymentType() : null,
    			offerTalent.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offerTalent.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType() : null,
    			offerTalent.getOffer().getSettlementOrder() != null ? offerTalent.getOffer().getSettlementOrder().getStatus() : null
//    			offerTalent.getOffer().getTalent().getImage1(),
//    			offerTalent.getOffer().getTalent().getOccupation(),
//    			offerTalent.getOffer().getTalent().getBirthdate(),
//    			offerTalent.getOffer().getTalent().getRoots(),
//    			offerTalent.getOffer().getTalent().getBlogUrl(),
//    			offerTalent.getOffer().getTalent().getTwitterUrl(),
//    			offerTalent.getOffer().getTalent().getInstagramUrl(),
//    			offerTalent.getOffer().getTalent().getProfile(),
//    			offerTalent.getOffer().getTalent().getPrice(),
//    			offerTalent.getOffer().getTalent().getUserByUserId().getUsergenretags() == null ? Collections.emptyList() : offerTalent.getOffer().getTalent().getUserByUserId().getUsergenretags().stream().filter( usergenretag -> {
//                    return usergenretag.getUserid() == offerTalent.getOffer().getTalent().getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
//                })
//                .map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList())
        );
    }
 
}