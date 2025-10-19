package jp.cloudcasting.bijin.portal.dto.enterprise;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import jp.cloudcasting.bijin.portal.dto.OfferRejectForDisplayDto;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 応募者 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class EnterpriseJobSubscriberLimitDto {
    private Long id;
    private Long version;
    private Long userId;
    private Byte typeId;
    private String profileCode;
    private String nickname;
    private String imagePath;
    private Date birthdate;
    private String age;
    private String gender;
    private int height;
    private Byte currentPrefecturesId;
    private Byte bornPrefectureId;
    private String occupation;
    private Integer twitterFollowerCount;
    private Integer instagramFollowerCount;
    private String catchCopy;
    private String myAppeal;
    private String youtubeUrl;
    private String experience;
    private String performance;
    private Boolean hasMarriage;
    private Boolean hasChild;
    private Short weight;
    private byte bust;
    private byte waist;
    private byte hip;
    private String shoeSize;
    private Boolean productionAffiliation;
    private String productionName;
    private int clientUnreadMessageCount;
    private Byte subscriberStatus;
    private String subscriberStatusText;
    private boolean isSettlementOrder;
    private String subscriberMyAppeal;
    private String freeAnswer1;
    private String freeAnswer2;
    private String freeAnswer3;
    private String freeAnswer4;
    private String freeAnswer5;
    private String picture1;
    private String picture2;
    private String twitterName;
    private String instagramAccount;
    private List<Long> castGenreIdList;
    private List<GenretagDto> genretags;
    private OfferRejectForDisplayDto offerReject;
    private String movie; //HBLab 20210303 Add movie
    private CancelType cancelType;
    private String videoUrl;
    private Byte settlementStatus;

    public EnterpriseJobSubscriberLimitDto(Subscriber subscriber) {
        this(
                subscriber.getId(),
                subscriber.getVersion(),
                subscriber.getModel().getUserId(),
                subscriber.getModel().getUser().getTypeId(),
                subscriber.getProfileCode(),
                subscriber.getNickname() != null ? subscriber.getNickname() : subscriber.getModel().getUser().getName(),
                subscriber.getImagePath(),
                subscriber.getModel() != null ? subscriber.getModel().getBirthdate() : null,
                subscriber.getAge(),
                subscriber.getModel() != null ? subscriber.getModel().getGender() : null,
                subscriber.getHeight(),
                subscriber.getModel() != null ? subscriber.getModel().getCurrentPrefecturesId() : (byte)0,
                (subscriber.getModel() != null && subscriber.getModel().getPrefectureId() != null) ? subscriber.getModel().getPrefectureId() : (byte)0,
                subscriber.getModel() != null ? subscriber.getModel().getOccupation() : null,
                subscriber.getModel() != null ? subscriber.getModel().getTwitterFollowerCount() : null,
                subscriber.getModel() != null ? subscriber.getModel().getInstagramFollowerCount() : null,
                subscriber.getModel() != null ? subscriber.getModel().getCatchCopy() : null,
                subscriber.getModel() != null ? subscriber.getModel().getMyAppeal() : null,
                subscriber.getModel() != null ? subscriber.getModel().getYoutubeUrl() : null,
                subscriber.getModel() != null ? subscriber.getModel().getExperience() : null,
                subscriber.getModel() != null ? subscriber.getModel().getPerformance() : null,
                subscriber.getModel() != null ? subscriber.getModel().getHasMarriage() : null,
                subscriber.getModel() != null ? subscriber.getModel().getHasChild() : null,
                subscriber.getModel() != null ? subscriber.getModel().getWeight() : null,
                subscriber.getModel() != null ? subscriber.getModel().getBust() : null,
                subscriber.getModel() != null ? subscriber.getModel().getWaist() : null,
                subscriber.getModel() != null ? subscriber.getModel().getHip() : null,
                subscriber.getModel() != null ? subscriber.getModel().getShoeSize() : null,
                subscriber.getModel() != null ? subscriber.getModel().getProductionAffiliation() : null,
                subscriber.getModel() != null ? subscriber.getModel().getProductionName() : null,
                countClientUnreadMessages(subscriber.getMessages()),
                subscriber.getSubscriberStatus(),
                subscriber.getSubscriberStatusText(),
                subscriber.getSettlementOrderId() != null ? true : false,
                subscriber.getMyAppeal(),
                subscriber.getFreeAnswer1(),
                subscriber.getFreeAnswer2(),
                subscriber.getFreeAnswer3(),
                subscriber.getFreeAnswer4(),
                subscriber.getFreeAnswer5(),
                subscriber.getPicture1(),
                subscriber.getPicture2(),
                subscriber.getModel().getSns() != null ? subscriber.getModel().getSns().getTwitterAccountName() : null,
                subscriber.getModel().getInstagramAccount(),
                subscriber.getModel() != null ? getCastGenreList(subscriber.getModel().getCastGenreList()) : null,
                subscriber.getModel().getUser().getUsergenretags() == null ? Collections.emptyList() : subscriber.getModel().getUser().getUsergenretags().stream().filter( usergenretag -> {
                    return usergenretag.getUserid() == subscriber.getModel().getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
                }).map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList()),
                null,
                subscriber.getMovie(), //HBLab 20210303 Add value for video
                null,
                subscriber.getVideoUrl(),
                subscriber.getSettlementStatus()
        );
    }

    public EnterpriseJobSubscriberLimitDto(Offer offer, OfferRejectForDisplayDto offerRejectForDisplayDto) {
        this(
                offer.getId(),
                offer.getTalent().getUser().getVersion(),
                offer.getTalent().getUserId(),
                offer.getTalent().getUser().getTypeId(),
                offer.getTalent().getProfileCode(),
                offer.getTalent().getUser().getName(),
                offer.getTalent().getBmsImageHash1(),
                offer.getTalent() != null ? offer.getTalent().getBirthdate() : null,
                offer.getTalent().getBirthdate() != null ? String.valueOf(calcAge(offer.getTalent().getBirthdate(),new Date())) : null,
                offer.getTalent() != null ? offer.getTalent().getGender() : null,
                offer.getTalent().getHeight(),
                offer.getTalent() != null ? offer.getTalent().getCurrentPrefecturesId() : (byte)0,
                (offer.getTalent() != null && offer.getTalent().getPrefectureId() != null) ? offer.getTalent().getPrefectureId() : (byte)0,
                offer.getTalent() != null ? offer.getTalent().getOccupation() : null,
                offer.getTalent() != null ? offer.getTalent().getTwitterFollowerCount() : null,
                offer.getTalent() != null ? offer.getTalent().getInstagramFollowerCount() : null,
                offer.getTalent() != null ? offer.getTalent().getCatchCopy() : null,
                offer.getTalent() != null ? offer.getTalent().getMyAppeal() : null,
                offer.getTalent() != null ? offer.getTalent().getYoutubeUrl() : null,
                offer.getTalent() != null ? offer.getTalent().getExperience() : null,
                offer.getTalent() != null ? offer.getTalent().getPerformance() : null,
                offer.getTalent() != null ? offer.getTalent().getHasMarriage() : null,
                offer.getTalent() != null ? offer.getTalent().getHasChild() : null,
                offer.getTalent() != null ? offer.getTalent().getWeight() : null,
                offer.getTalent() != null ? offer.getTalent().getBust() : null,
                offer.getTalent() != null ? offer.getTalent().getWaist() : null,
                offer.getTalent() != null ? offer.getTalent().getHip() : null,
                offer.getTalent() != null ? offer.getTalent().getShoeSize() : null,
                offer.getTalent() != null ? offer.getTalent().getProductionAffiliation() : null,
                offer.getTalent() != null ? offer.getTalent().getProductionName() : null,
                countClientUnreadMessages(offer.getMessages()),
                offer.getStatus() == null ? -1 : offer.getStatus(),
                offer.getStatusText(),
                offer.getSettlementOrderId() != null ? true : false,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                offer.getTalent().getSns() != null ? offer.getTalent().getSns().getTwitterAccountName() : null,
                offer.getTalent().getInstagramAccount(),
                offer.getTalent() != null ? getCastGenreList(offer.getTalent().getCastGenreList()) : null,
                offer.getTalent().getUser().getUsergenretags() == null ? Collections.emptyList() : offer.getTalent().getUser().getUsergenretags().stream().filter( usergenretag -> {
                    return usergenretag.getUserid() == offer.getTalent().getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
                }).map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList()),
                offerRejectForDisplayDto,
                null, //HBLab 20210303 Add value for video
                null,
                null,
                offer.getSettlementStatus()
        );
    }

    public static int calcAge(Date birthday, Date now) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return (Integer.parseInt(sdf.format(now)) - Integer.parseInt(sdf.format(birthday))) / 10000;
    }

    public static int countClientUnreadMessages(List<Message> messages) {
        int count = 0;
        if (messages == null) {
            return count;
        }
        for (Message message : messages) {
            if ((message.getReceiverType() == (byte) 1 
                    || (message.getSenderType() == (byte) 2 && (message.getReceiverType() == (byte) 3 || message.getReceiverType() == (byte) 8)))
                    && !message.isReadFlg()) {
                count++;
            }
        }
        return count;
    }

    private static List<Long> getCastGenreList(List<CastGenreRelation> castGenreList) {
		List<Long> resultList = new ArrayList<Long>();
		for (CastGenreRelation entity : castGenreList) {
			resultList.add(entity.getGenreId());
		}
		return resultList;
	}
}

