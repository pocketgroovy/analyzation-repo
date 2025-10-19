package jp.cloudcasting.bijin.portal.dto.agent;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * 案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientJobDto {
    private long id;
    private long version;
    private String jobToken;
    private String jobName;
    private byte jobType;
    private String jobDetails;
    private String url;
    private byte approvalStatus;
    private String approvalNotes;
    private String clientName;
    private String clientDetails;
    private Short applicantCount;
    private Date recruitmentStartDatetime;
    private Date recruitmentEndDatetime;
    private String mainImg;
    private String catchCopy;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Date workMeetingDatetime;
    private String workDetails;
    private String workPlace;
    private String workPrefectureId;
    private Integer transportationFee;
    private Byte transportationFeeType;
    private Integer appearanceFee;
    private Byte recruitmentAgeMin;
    private Byte recruitmentAgeMax;
    private String recruitmentNotes;
    private Short passLevel;
    private String notes;
    private String selectionMethod;
    private Date selectionAnnouncement;
    private String img1;
    private String img1Caption;
    private String img2;
    private String img2Caption;
    private String img3;
    private String img3Caption;
    private String freeQuestion1;
    private String freeQuestion2;
    private String freeQuestion3;
    private String freeQuestion4;
    private String freeQuestion5;
    private String picture1Caption;
    private String picture2Caption;
    private String notes2;
    private String mailText;
    private Date registerDatetime;
    private long clientId;
    private boolean subscriberCheck;
    private boolean subscriberCheckStatusApp;
    private boolean subscriberCheckStatusPass;
    private boolean subscriberCheckStatusSub;
    private int subscriberNumber;
    private Byte clientPaymentType;
    private Byte clientAccountType;
    private Byte settlementOrderAccountType;
    private Byte settlementOrderPaymentType;
    private Byte settlementOrderStatus;
    private Date settlementOrderDate;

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
    
    private Boolean hasUnReadMessage;
    private List<Long> castIds = new ArrayList<>();
    HashMap<Long, String> castProfileCodes = new HashMap<Long, String>();
    HashMap<Long, String> castImages = new HashMap<Long, String>();
    HashMap<Long, String> castNames = new HashMap<Long, String>();
    
    private Byte reportFlag;
    private boolean unratedFlag;
    private int establishmentCount;
    private int passingEstablishmentCount;
    private int workedCount;
    private int subscriberCount;

    public ClientJobDto(Job job) {
        this(
                job.getId(), 
                job.getVersion(), 
                BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()), 
                job.getJobName(), 
                job.getJobType(),
                job.getJobDetails(), 
                job.getUrl(), 
                job.getApprovalStatus(), 
                job.getApprovalNotes(), 
                job.getClientName(),
                job.getClientDetails(),
                job.getApplicantCount(),
                job.getRecruitmentStartDatetime(),
                job.getRecruitmentEndDatetime(), 
                job.getMainImg(), 
                job.getCatchCopy(), 
                job.getWorkStartDatetime(),
                job.getWorkEndDatetime(), 
                job.getWorkMeetingDatetime(), 
                job.getWorkDetails(), 
                job.getWorkPlace(),
                job.getWorkPrefectureId(), 
                job.getTransportationFee(), 
                job.getTransportationFeeType(),
                job.getAppearanceFee(), 
                job.getRecruitmentAgeMin(), 
                job.getRecruitmentAgeMax(),
                job.getRecruitmentNotes(), 
                job.getPassLevel(), 
                job.getNotes(), 
                job.getSelectionMethod(),
                job.getSelectionAnnouncement(),
                job.getImg1(),
                job.getImg1Caption(), 
                job.getImg2(), 
                job.getImg2Caption(), 
                job.getImg3(), 
                job.getImg3Caption(),
                job.getFreeQuestion1(), 
                job.getFreeQuestion2(), 
                job.getFreeQuestion3(), 
                job.getFreeQuestion4(),
                job.getFreeQuestion5(), 
                job.getPicture1Caption(), 
                job.getPicture2Caption(), 
                job.getNotes2(),
                job.getMailText(), 
                job.getRegisterDatetime(), 
                job.getClient().getUserId(),
                subscriberCheck(job.subscribers, job.getId()), 
                subscriberCheckStatus(job.subscribers, 0),
                subscriberCheckStatus(job.subscribers, 2), 
                subscriberCheckStatus(job.subscribers, 3),
                job.getJobType() == 0 ? job.subscribers.size() : job.offers.size(),
                job.getClient().getSettlement() != null ? job.getClient().getSettlement().getPaymentType() : null,
                job.getClient().getSettlement() != null ? job.getClient().getSettlement().getAccountType() : null,
                !ListUtils.isEmpty(job.getSettlementOrders()) ? job.getSettlementOrders().iterator().next().getAccountType() : null,
                !ListUtils.isEmpty(job.getSettlementOrders()) ? job.getSettlementOrders().iterator().next().getPaymentType() : null,
                !ListUtils.isEmpty(job.getSettlementOrders()) ? job.getSettlementOrders().iterator().next().getStatus() : null,
                !ListUtils.isEmpty(job.getSettlementOrders()) ? job.getSettlementOrders().iterator().next().getTransactionDatetime() : null,
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageNoLimit() : null,
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageStart() : null,
                job.getOfferItem() != null ? job.getOfferItem().getImageUsageEnd() : null,
                job.getOfferItem() != null ? job.getOfferItem().getAcceptsSuggestions() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionScope() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionStart() : null,
                job.getOfferItem() != null ? job.getOfferItem().getContentionEnd() : null,
                job.getOfferItem() != null ? job.getOfferItem().getInformationRelease() : null,
                job.getOfferItem() != null ? job.getOfferItem().getInformationPlace() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsUsage() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsUrl() : null,
                job.getJobType() == 0 ? hasUnreadMessages(job.getSubscribers(),(byte)1) : hasUnreadOfferMessages(job.getOffers(),(byte)1),
                job.getJobType() == 1 ? receiverIds(job.getOffers()) : null,
                job.getJobType() == 1 ? receiverProfileCodes(job.getOffers()) : null,
                job.getJobType() == 1 ? receiverImages(job.getOffers()) : null,
                job.getJobType() == 1 ? receiverNames(job.getOffers()) : null,
                job.getReportFlag(),
                job.getJobType() == 0 ? unratedSubscriber(job.getSubscribers()) : unratedOffer(job.getOffers()),
                job.getJobType() == 0 ? countEstablishment(job.getSubscribers(),job.getOffers()) : countEstablishment(job.getSubscribers(),job.getOffers()),
                job.getJobType() == 0 ? countPassingEstablishment(job.getSubscribers(),job.getOffers()) : countPassingEstablishment(job.getSubscribers(),job.getOffers()),
                job.getJobType() == 0 ? countWorked(job.getSubscribers(),job.getOffers()) : countWorked(job.getSubscribers(),job.getOffers()),
                job.getSubscribers().isEmpty() ?  0 : job.getSubscribers().size()
            );
    }

    //案件ごとの成立数(決済待ちor決済済み)をカウント
    private static int countEstablishment(List<Subscriber> subscribers, List<Offer> offers) {
        int count = 0;

        if(!subscribers.isEmpty() && offers.isEmpty()){
            for(Subscriber subscriber : subscribers){
                if(subscriber.getSubscriberStatus() == 2) count++;
            }
        }else if(subscribers.isEmpty() && !offers.isEmpty()){
            for(Offer offer : offers){
                if(offer.getStatus() != null){
                    if(offer.getStatus() == 8 || offer.getStatus() == 10) count++;
                }
            }
        }else {

        }
        return count;
    }
    
  //案件ごとの成立数(決済済み)をカウント
    private static int countPassingEstablishment(List<Subscriber> subscribers, List<Offer> offers) {
        int count = 0;

        if(!subscribers.isEmpty() && offers.isEmpty()){
            for(Subscriber subscriber : subscribers){
                if(subscriber.getSubscriberStatus() == 2){
                	if(subscriber.getSettlementOrderId() != null) count++;
                }
            }
        }else if(subscribers.isEmpty() && !offers.isEmpty()){
            for(Offer offer : offers){
                if(offer.getStatus() != null){
                    if(offer.getStatus() == 8 || offer.getStatus() == 10) 
                    	if(offer.getSettlementOrderId() != null)count++;
                }
            }
        }else {

        }
        return count;
    }
    
  //案件ごとの稼働人数をカウント
    private static int countWorked(List<Subscriber> subscribers, List<Offer> offers) {
        int count = 0;

        if(!subscribers.isEmpty() && offers.isEmpty()){
            for(Subscriber subscriber : subscribers){
                if(subscriber.getReport() != null){ 
                	 for(Report report : subscriber.getReport()){
                		 if(report.getStatus() != null){
                			 if(report.getStatus() == 1 && report.getReporterType() == 1) count++;
                		 }
                	 }
                }
            }
        }else if(subscribers.isEmpty() && !offers.isEmpty()){
            for(Offer offer : offers){
                if(offer.getStatus() != null){	
                    if(offer.getReport() != null) 
                    	for(Report report : offer.getReport()){
                    		if(report.getStatus() != null){
                   		 		if(report.getStatus() == 1 && report.getReporterType() == 1) count++;
                    		}
                   	 }
                }
            }
        }else {

        }
        return count;
    }


    public static boolean subscriberCheck(final List<Subscriber> subscribers, final long job) {
        for (Subscriber subscriber : subscribers) {
            if (subscriber.getJob().getId() == job) {
                return true;
            }
        }
        return false;
    }

    public static boolean subscriberCheckStatus(final List<Subscriber> subscribers, final int status) {
        for (Subscriber subscriber : subscribers) {
            if (subscriber.getSubscriberStatus() == status) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasUnreadOfferMessages(final List<Offer> offers, final byte receiverUserType) {
        for (Offer offer : offers) {
            for (Message message : offer.getMessages()) {
                if (message.isReadFlg() == false && message.getReceiverType() == receiverUserType) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean hasUnreadMessages(final List<Subscriber> subscribers, final byte receiverUserType) {
        for (Subscriber subscriber : subscribers) {
            for (Message message : subscriber.getMessages()) {
                if (message.isReadFlg() == false && message.getReceiverType() == receiverUserType) {
                    return true;
                }
            }
        }

        return false;
    }
    
    public static List<Long> receiverIds(final List<Offer> offers) {
        List<Long> receiverIdList = new ArrayList<>();
        for (Offer offer : offers) {
            receiverIdList.add(offer.getUserByReceiverId().getId());
        }
        return receiverIdList;
    }
    
    public static HashMap<Long, String> receiverProfileCodes(final List<Offer> offers) {
        HashMap<Long, String> receiverList = new HashMap<Long, String>();
        for (Offer offer : offers) {
            receiverList.put(offer.getUserByReceiverId().getId(),offer.getUserByReceiverId().getModels().iterator().next().getProfileCode());
        }
        return receiverList;
    }

    public static HashMap<Long, String> receiverNames(final List<Offer> offers) {
        HashMap<Long, String> receiverList = new HashMap<Long, String>();
        for (Offer offer : offers) {
            receiverList.put(offer.getUserByReceiverId().getId(),offer.getUserByReceiverId().getName());
        }
        return receiverList;
    }
    
    public static HashMap<Long, String> receiverImages(final List<Offer> offers) {
        HashMap<Long, String> receiverList = new HashMap<Long, String>();
        for (Offer offer : offers) {
            receiverList.put(offer.getUserByReceiverId().getId(),offer.getUserByReceiverId().getModels().iterator().next().getBmsImageHash1());
        }
        return receiverList;
    }

    public static boolean unratedSubscriber(final List<Subscriber> subscribers){
        boolean check = false;
        if(subscribers != null){
            for(Subscriber subscriber : subscribers){
                if(subscriber.getSettlementOrderId() != null){
                    check = true;
                }
            }
            return check;
        }else {
            return check;
        }
    }

    public static boolean unratedOffer(final List<Offer> offers){
        boolean check = false;
        if(offers != null){
            for(Offer offer : offers){
                if(offer.getSettlementOrderId() != null){
                    check = true;
                }
            }
            return check;
        }else {
            return check;
        }
    }
}
