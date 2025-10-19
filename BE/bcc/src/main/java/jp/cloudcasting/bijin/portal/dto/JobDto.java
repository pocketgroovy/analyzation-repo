package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.JobSimple;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.helper.DateHelper;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * 案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobDto {

    private long id;
    private long version;
    private String jobToken;
    private String token;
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
    private String jobCatchCopy;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Date workMeetingDatetime;
    private String workDetails;
    private String workPlace;
    private String workAddress;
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

    private byte recommendLevel;
    private String recommendImg;
    private Date recommendDatetime;
    private Byte openFlag;
    private List<UpdateFeeDto> addFeeList;
    private String genre;
    
    // subscriberにひとりでも「未判定」のキャストがいればtrue
    private Boolean subscriberUnjougeFlag;
    // subscriberにひとりでも「合格」かつ「未決済」のキャストがいればtrue
    private Boolean subscriberUnsettlementFlag;
    // subscriberが全員「不合格」であればtrue
    private Boolean subscriberFailureFlag;
    // offerのキャストが全員「オファー中」か「検討中」の場合true
    private Boolean offerInofferFlag;
    // offerのキャスト全員が「不合格」の場合true
    private Boolean offerFailureFlag;
    // offerにひとりでも「検討中（cast側OK）」のキャストがいればtrue
    private Boolean offerUnsettlementFlag;
    // offerにひとりでも「成立（決済済）」のキャストがいればtrue
    private Boolean offerPaiedFlag;

    // 画面表示用の案件ステータスコード
    private Integer jobStatusCode;
    
    // step1 at creating a job
    private String main;
    private Integer offerType;
    
    // step2 at creating a job
    private Byte weatherCondition;
    private String inBadCondition;
    private String clientPreparation;
    private String clientPreparationDetail;
    private Byte castPreparation;
    private String castPreparationDetail;
    private Byte gender;
    private String movieCaption;
    
    // 追加
    private Integer snsPostCount;
    private Byte snsPostCondition;
    private String snsPostConditionDetail;
    private Byte competitiveExclusionLimit;
    private String copyrightedMatterialPlaceDetail;
	private Byte copyrightedMatterialLimit;

	private Byte setLimit;
    private List<String> showAgencyList;
    private int castRecommendNumber; //Count cast recommend
    private Boolean adminJobSettlementStatus;
    private Byte snsCheckOptionBeforePosting;
    private Byte snsReport;
    private Float serviceCastFee;
    private Boolean isPaidJob;
	private Boolean openForRecommend;
    private Byte testFlg;

    public JobDto(Job job) {
        this(
                job.getId(), 
                job.getVersion(), 
                BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()), 
                job.getJobToken(),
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
                job.getJobCatchCopy(),
                job.getWorkStartDatetime(),
                job.getWorkEndDatetime(), 
                job.getWorkMeetingDatetime(), 
                job.getWorkDetails(), 
                job.getWorkPlace(),
                job.getWorkAddress(),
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
                job.getRecommendLevel(),
                job.getRecommendImg(),
                job.getRecommendRegisterDatetime(),
                job.getOpenFlag(),
                null,
                job.getGenre(),
                job.getJobType() == 0 ? isSubscriberUnjougeFlag(job.getSubscribers()) : false,
                job.getJobType() == 0 ? isSubscriberUnsettlementFlag(job.getSubscribers()) : false,
                job.getJobType() == 0 ? isSubscriberFailureFlag(job.getSubscribers()) : false,
                job.getJobType() == 1 ? isOfferInofferFlag(job.getOffers()) : false,
                job.getJobType() == 1 ? isOfferFailureFlag(job.getOffers()) : false,
                job.getJobType() == 1 ? isOfferUnsettlementFlag(job.getOffers()) : false,
                job.getJobType() == 1 ? isOfferPaiedFlag(job.getOffers()) : false,
                setJobStatusCode(job.getJobType(), job.getApprovalStatus(), job.getRecruitmentStartDatetime(), job.getRecruitmentEndDatetime(), job.getSelectionAnnouncement(), job.getWorkStartDatetime(), job.getWorkEndDatetime(), 
                        job.getJobType() == 0 ? isSubscriberUnjougeFlag(job.getSubscribers()) : false,
                        job.getJobType() == 0 ? isSubscriberUnsettlementFlag(job.getSubscribers()) : false,
                        job.getJobType() == 0 ? isSubscriberFailureFlag(job.getSubscribers()) : false, 
                        job.getJobType() == 1 ? isOfferInofferFlag(job.getOffers()) : false, 
                        job.getJobType() == 1 ? isOfferFailureFlag(job.getOffers()) : false, 
                        job.getJobType() == 1 ? isOfferUnsettlementFlag(job.getOffers()) : false, 
                        job.getJobType() == 1 ? isOfferPaiedFlag(job.getOffers()) : false, 
                        job.getReportFlag(),
                        job.getJobType() == 0 ? job.subscribers.size() : job.offers.size(),
                        !ListUtils.isEmpty(job.getSettlementOrders()) ? job.getSettlementOrders().iterator().next().getStatus() : null
                ),
                job.getMain(),
                job.getOfferType(),
                job.getWeatherCondition(),
                job.getInBadCondition(),
                job.getClientPreparation(),
                job.getClientPreparationDetail(),
                job.getCastPreparation(),
                job.getCastPreparationDetail(),
                job.getGender(),
                job.getMovieCaption(),
                job.getOfferItem() != null ? job.getOfferItem().getSnsPostCount() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsPostCondition() : null,
                job.getOfferItem() != null ? job.getOfferItem().getSnsPostConditionDetail() : null,
                job.getOfferItem() != null ? job.getOfferItem().getCompetitiveExclusionLimit() : null,
                job.getOfferItem() != null ? job.getOfferItem().getCopyrightedMatterialPlaceDetail() : null,
				job.getOfferItem() != null ? job.getOfferItem().getCopyrightedMatterialLimit() : null,
                job.getSetLimit(),
                StringUtils.isEmpty(job.getShowAgencies()) ? null : Arrays.asList(job.getShowAgencies().split(",")),
                 0,
                null,
                job.getSnsCheckOptionBeforePosting(),
                job.getSnsReport(),
                job.getServiceCastFee(),
                null,
				job.getOpenForRecommend(),
                job.getTestFlg()
            );
    }

    public JobDto(JobSimple jobSimple) {
        this(
        		jobSimple.getId(), 
        		jobSimple.getVersion(), 
                BigIntObfuscator.obfuscateForJobId(jobSimple.getId(), jobSimple.getJobType()), 
                jobSimple.getJobToken(),
                jobSimple.getJobName(), 
                jobSimple.getJobType(),
                jobSimple.getJobDetails(), 
                jobSimple.getUrl(), 
                jobSimple.getApprovalStatus(), 
                jobSimple.getApprovalNotes(), 
                jobSimple.getClientName(),
                jobSimple.getClientDetails(),
                jobSimple.getApplicantCount(),
                jobSimple.getRecruitmentStartDatetime(),
                jobSimple.getRecruitmentEndDatetime(), 
                jobSimple.getMainImg(), 
                jobSimple.getCatchCopy(),
                jobSimple.getJobCatchCopy(),
                jobSimple.getWorkStartDatetime(),
                jobSimple.getWorkEndDatetime(), 
                jobSimple.getWorkMeetingDatetime(), 
                jobSimple.getWorkDetails(), 
                jobSimple.getWorkPlace(),
                jobSimple.getWorkAddress(),
                jobSimple.getWorkPrefectureId(), 
                jobSimple.getTransportationFee(), 
                jobSimple.getTransportationFeeType(),
                jobSimple.getAppearanceFee(), 
                jobSimple.getRecruitmentAgeMin(), 
                jobSimple.getRecruitmentAgeMax(),
                jobSimple.getRecruitmentNotes(), 
                jobSimple.getPassLevel(), 
                jobSimple.getNotes(), 
                jobSimple.getSelectionMethod(),
                jobSimple.getSelectionAnnouncement(),
                jobSimple.getImg1(),
                jobSimple.getImg1Caption(), 
                jobSimple.getImg2(), 
                jobSimple.getImg2Caption(), 
                jobSimple.getImg3(), 
                jobSimple.getImg3Caption(),
                jobSimple.getFreeQuestion1(), 
                jobSimple.getFreeQuestion2(), 
                jobSimple.getFreeQuestion3(), 
                jobSimple.getFreeQuestion4(),
                jobSimple.getFreeQuestion5(), 
                jobSimple.getPicture1Caption(), 
                jobSimple.getPicture2Caption(), 
                jobSimple.getNotes2(),
                jobSimple.getMailText(), 
                jobSimple.getRegisterDatetime(), 
                jobSimple.getClientId(),
                false,
                false,
                false,
                false,
                0,
                null,
                null,
                null,
                null,
                null,
                null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getImageUsageNoLimit() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getImageUsageStart() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getImageUsageEnd() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getAcceptsSuggestions() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getContentionScope() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getContentionStart() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getContentionEnd() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getInformationRelease() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getInformationPlace() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getSnsUsage() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getSnsUrl() : null,
                false,
                null,
                null,
                null,
                null,
                jobSimple.getReportFlag(),
                false,
                0,
                jobSimple.getRecommendLevel(),
                jobSimple.getRecommendImg(),
                jobSimple.getRecommendRegisterDatetime(),
                jobSimple.getOpenFlag(),
                null,
                jobSimple.getGenre(),
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                setJobStatusCode(jobSimple.getJobType(), jobSimple.getApprovalStatus(), jobSimple.getRecruitmentStartDatetime(), jobSimple.getRecruitmentEndDatetime(), jobSimple.getSelectionAnnouncement(), jobSimple.getWorkStartDatetime(), jobSimple.getWorkEndDatetime(), 
                        false,
                        false,
                        false, 
                        false, 
                        false, 
                        false, 
                        false, 
                        jobSimple.getReportFlag(),
                        0,
                        null
                ),
                jobSimple.getMain(),
                jobSimple.getOfferType(),
                jobSimple.getWeatherCondition(),
                jobSimple.getInBadCondition(),
                jobSimple.getClientPreparation(),
                jobSimple.getClientPreparationDetail(),
                jobSimple.getCastPreparation(),
                jobSimple.getCastPreparationDetail(),
                jobSimple.getGender(),
                jobSimple.getMovieCaption(),
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getSnsPostCount() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getSnsPostCondition() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getSnsPostConditionDetail() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getCompetitiveExclusionLimit() : null,
                jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getCopyrightedMatterialPlaceDetail() : null,
				jobSimple.getOfferItem() != null ? jobSimple.getOfferItem().getCopyrightedMatterialLimit() : null,
				jobSimple.getSetLimit(),
                StringUtils.isEmpty(jobSimple.getShowAgencies()) ? null : Arrays.asList(jobSimple.getShowAgencies().split(",")),
                0,
                null,
                jobSimple.getSnsCheckOptionBeforePosting(),
                jobSimple.getSnsReport(),
                null,
                null,
				jobSimple.getOpenForRecommend(),
                jobSimple.getTestFlg()
            );
    }

    //admin 案件一覧
    public JobDto(long id, 
    		long version, 
    		String jobToken, 
    		String token,
    		String jobName, 
    		byte jobType, 
    		String jobDetails, 
    		String url, 
    		byte approvalStatus, 
    		String approvalNotes, 
    		String clientName, 
    		String clientDetails, 
    		Short applicantCount, 
    		Date recruitmentStartDatetime, 
    		Date recruitmentEndDatetime, 
    		String mainImg, 
    		String catchCopy,
    		String jobCatchCopy,
    		Date workStartDatetime, 
    		Date workEndDatetime, 
    		Date workMeetingDatetime, 
    		String workDetails, 
    		String workPlace, 
    		String workAddress, 
    		String workPrefectureId, 
    		Integer transportationFee, 
    		Byte transportationFeeType, 
    		Integer appearanceFee, 
    		Byte recruitmentAgeMin, 
    		Byte recruitmentAgeMax, 
    		String recruitmentNotes, 
    		Short passLevel, 
    		String notes, 
    		String selectionMethod, 
    		Date selectionAnnouncement,
    		String img1, 
    		String img1Caption, 
    		String img2, 
    		String img2Caption, 
    		String img3, 
    		String img3Caption, 
    		String freeQuestion1, 
    		String freeQuestion2, 
    		String freeQuestion3, 
    		String freeQuestion4, 
    		String freeQuestion5, 
    		String picture1Caption, 
    		String picture2Caption, 
    		String mailText, 
    		Date registerDatetime, 
    		long clientId, 
    		Byte clientPaymentType, 
    		Byte clientAccountType, 
    		Byte settlementOrderAccountType, 
    		Byte settlementOrderPaymentType, 
    		Byte settlementOrderStatus, 
    		Date settlementOrderDate, 
    		Byte imageUsageNoLimit,
    		Date imageUsageStart, 
    		Date imageUsageEnd, 
    		Boolean acceptsSuggestions, 
    		String contentionScope, 
    		Date contentionStart, 
    		Date contentionEnd, 
    		Date informationRelease, 
    		String informationPlace, 
    		Byte snsUsage, 
    		String snsUrl, 
    		Byte reportFlag,
    		int subscriberNumber,
    		byte recommendLevel,
    		String recommendImg,
    		Date recommendDatetime,
    		Byte openFlag,
    		String genre,
    		String main,
    		int offerType,
    		Byte weatherCondition,
    		String inBadCondition,
    		String clientPreparation,
    		String clientPreparationDetail,
    		Byte castPreparation,
    		String castPreparationDetail,
    		Byte gender,
    		String movieCaption,
    		Integer snsPostCount,
    		Byte snsPostCondition,
    		String snsPostConditionDetail,
    		Byte competitiveExclusionLimit,
    		String copyrightedMatterialPlaceDetail,
    		Byte copyrightedMatterialLimit,
    		Byte setLimit,
    		String showAgencies,
    		Byte snsCheckOptionBeforePosting,
    		Byte snsReport,
    		Float serviceCastFee,
    		Boolean isPaidJob,
			Boolean openForRecommend
    	){
    	this.id = id;
    	this.version = version;
    	this.jobToken = BigIntObfuscator.obfuscateForJobId(id, jobType);
    	this.token = token;
    	this.jobName = jobName;
    	this.jobType = jobType;
    	this.jobDetails = jobDetails;
    	this.url = url;
    	this.approvalStatus = approvalStatus;
    	this.approvalNotes = approvalNotes;
    	this.clientName = clientName;
    	this.clientDetails = clientDetails;
    	this.applicantCount = applicantCount;
    	this.recruitmentStartDatetime = recruitmentStartDatetime;
    	this.recruitmentEndDatetime = recruitmentEndDatetime;
    	this.mainImg = mainImg;
    	this.catchCopy = catchCopy;
    	this.jobCatchCopy = jobCatchCopy;
    	this.workStartDatetime = workStartDatetime;
    	this.workEndDatetime = workEndDatetime;
    	this.workMeetingDatetime = workMeetingDatetime;
    	this.workDetails = workDetails;
    	this.workPlace = workPlace;
    	this.workAddress = workAddress;
    	this.workPrefectureId = workPrefectureId;
    	this.transportationFee = transportationFee;
    	this.transportationFeeType = transportationFeeType;
    	this.appearanceFee = appearanceFee;
    	this.recruitmentAgeMin = recruitmentAgeMin;
    	this.recruitmentAgeMax = recruitmentAgeMax;
    	this.recruitmentNotes = recruitmentNotes;
    	this.passLevel = passLevel;
    	this.notes = notes;
    	this.selectionMethod = selectionMethod;
    	this.selectionAnnouncement = selectionAnnouncement;
    	this.img1 = img1;
    	this.img1Caption = img1Caption;
    	this.img2 = img2;
    	this.img2Caption = img2Caption;
    	this.img3 = img3;
    	this.img3Caption = img3Caption;
    	this.freeQuestion1 = freeQuestion1;
    	this.freeQuestion2 = freeQuestion2;
    	this.freeQuestion3 = freeQuestion3;
    	this.freeQuestion4 = freeQuestion4;
    	this.freeQuestion5 = freeQuestion5;
    	this.picture1Caption = picture1Caption;
    	this.picture2Caption = picture2Caption;
    	this.notes2 = notes2;
    	this.mailText = mailText;
    	this.registerDatetime = registerDatetime;
    	this.clientId = clientId;
    	this.clientPaymentType = clientPaymentType;
    	this.clientAccountType = clientAccountType;
    	this.settlementOrderAccountType = settlementOrderAccountType;
    	this.settlementOrderPaymentType = settlementOrderPaymentType;
    	this.settlementOrderStatus = settlementOrderStatus;
    	this.settlementOrderDate = settlementOrderDate;
    	this.imageUsageNoLimit = imageUsageNoLimit;
    	this.imageUsageStart = imageUsageStart;
    	this.imageUsageEnd = imageUsageEnd;
    	this.acceptsSuggestions = acceptsSuggestions;
    	this.contentionScope = contentionScope;
    	this.contentionStart = contentionStart;
    	this.contentionEnd = contentionEnd;
    	this.informationRelease = informationRelease;
    	this.informationPlace = informationPlace;
    	this.snsUsage = snsUsage;
    	this.snsUrl = snsUrl;
    	this.reportFlag = reportFlag;
    	this.subscriberNumber = subscriberNumber; 
    	this.recommendLevel = recommendLevel;
    	this.recommendImg = recommendImg;
    	this.recommendDatetime = recommendDatetime;
    	this.openFlag = openFlag;
    	this.genre = genre;
    	this.main = main;
    	this.offerType = offerType;
    	this.weatherCondition = weatherCondition;
    	this.inBadCondition = inBadCondition;
    	this.clientPreparation = clientPreparation;
    	this.clientPreparationDetail = clientPreparationDetail;
    	this.castPreparation = castPreparation;
    	this.castPreparationDetail = castPreparationDetail;
    	this.gender = gender;
    	this.movieCaption = movieCaption;
    	this.snsPostCount = snsPostCount;
    	this.snsPostCondition = snsPostCondition;
    	this.snsPostConditionDetail = snsPostConditionDetail;
    	this.competitiveExclusionLimit = competitiveExclusionLimit;
    	this.copyrightedMatterialPlaceDetail = copyrightedMatterialPlaceDetail;
		this.copyrightedMatterialLimit = copyrightedMatterialLimit;
		this.setLimit = setLimit;
        this.showAgencyList = StringUtils.isEmpty(showAgencies) ? null : Arrays.asList(showAgencies.split(","));
        this.snsCheckOptionBeforePosting = snsCheckOptionBeforePosting;
        this.snsReport = snsReport;
        this.serviceCastFee = serviceCastFee;
        this.isPaidJob = isPaidJob;
		this.openForRecommend = openForRecommend;
    }
    
    // クライアント案件一覧
    public JobDto(long id, 
            long version,
            long clientId,
    		String jobToken, 
    		String token,
    		String jobName, 
    		byte jobType, 
    		byte approvalStatus,
    		String approvalNotes,
    		Date registerDatetime, 
    		Date recruitmentStartDatetime, 
    		Date recruitmentEndDatetime, 
            String selectionMethod, 
    		Date selectionAnnouncement, 
    		Date workStartDatetime, 
            Date workEndDatetime, 
            Date workMeetingDatetime, 
    		Byte clientAccountType, 
    		String mainImg, 
    		String clientName, 
    		Boolean hasUnReadMessage,
    		Boolean unratedFlag,
    		Byte reportFlag,
    		Byte settlementOrderStatus,
    		int subscriberNumber,
    		String img1,
    		String img1Caption,
    		String img2,
    		String img2Caption,
    		String img3,
    		String img3Caption,
    		String freeQuestion1,
    		String freeQuestion2,
    		String freeQuestion3,
    		String freeQuestion4,
    		String freeQuestion5,
    		String picture1Caption,
    		String picture2Caption,
    		String clientDetails,
    		Short applicantCount,
    		String url,
    		String catchCopy,
    		String jobCatchCopy,
    		String jobDetails,
    		String notes,
    		Byte imageUsageNoLimit,
    		Date imageUsageStart,
    		Date imageUsageEnd,
    		Boolean acceptsSuggestions,
    		String contentionScope,
    		Date contentionStart,
    		Date contentionEnd,
    		Date informationRelease,
    		String informationPlace,
    		Byte snsUsage,
    		String snsUrl,
    		String workDetails,
    		String workPlace,
    		String workAddress,
    		String workPrefectureId,
    		Integer appearanceFee,
    		Byte recruitmentAgeMin,
    		Byte recruitmentAgeMax,
    		String recruitmentNotes,
    		Byte clientPaymentType,
    		Byte settlementOrderAccountType,
    		Byte settlementOrderPaymentType,
    		Byte openFlag,
    		String genre,
    		Boolean subscriberUnjougeFlag,
    		Boolean subscriberUnsettlementFlag,
    		Boolean subscriberFailureFlag,
    		Boolean offerInofferFlag,
    		Boolean offerFailureFlag,
    		Boolean offerUnsettlementFlag,
    		Boolean offerPaiedFlag,
    		String main,
    		int offerType,
    		Byte weatherCondition,
    		String inBadCondition,
    		String clientPreparation,
    		String clientPreparationDetail,
    		Byte castPreparation,
    		String castPreparationDetail,
    		Byte gender,
    		String movieCaption,
    		Integer snsPostCount,
    		Byte snsPostCondition,
    		String snsPostConditionDetail,
    		Byte competitiveExclusionLimit,
    		String copyrightedMatterialPlaceDetail,
    		Byte copyrightedMatterialLimit,
    		List<Long> castIds,
    		Byte snsCheckOptionBeforePosting,
    		Byte snsReport
    	){
    	this.id = id;
    	this.version = version;
    	this.clientId = clientId;
    	this.jobToken = BigIntObfuscator.obfuscateForJobId(id, jobType);
    	this.token = token;
    	this.jobName = jobName;
    	this.jobType = jobType;
    	this.approvalStatus = approvalStatus;
        this.approvalNotes = approvalNotes;
    	this.registerDatetime = registerDatetime;
    	this.recruitmentStartDatetime = recruitmentStartDatetime;
    	this.recruitmentEndDatetime = recruitmentEndDatetime;
        this.selectionMethod = selectionMethod;
    	this.selectionAnnouncement = selectionAnnouncement;
    	this.workStartDatetime = workStartDatetime;
        this.workEndDatetime = workEndDatetime;
        this.workMeetingDatetime = workMeetingDatetime;
    	this.clientAccountType = clientAccountType;
    	this.mainImg = mainImg;
    	this.clientName = clientName;
    	this.hasUnReadMessage = hasUnReadMessage;
    	this.unratedFlag = unratedFlag;
    	this.reportFlag = reportFlag;
    	this.settlementOrderStatus = settlementOrderStatus;
    	this.subscriberNumber = subscriberNumber;
    	this.img1 = img1;
    	this.img1Caption = img1Caption;
    	this.img2 = img2;
    	this.img2Caption = img2Caption;
    	this.img3 = img3;
    	this.img3Caption = img3Caption;
    	this.freeQuestion1 = freeQuestion1;
    	this.freeQuestion2 = freeQuestion2;
    	this.freeQuestion3 = freeQuestion3;
    	this.freeQuestion4 = freeQuestion4;
    	this.freeQuestion5 = freeQuestion5;
    	this.picture1Caption = picture1Caption;
    	this.picture2Caption = picture2Caption;
    	this.clientDetails = clientDetails;
    	this.applicantCount = applicantCount;
    	this.url = url;
    	this.catchCopy = catchCopy;
    	this.jobCatchCopy = jobCatchCopy;
    	this.jobDetails = jobDetails;
    	this.notes = notes;
    	this.imageUsageNoLimit = imageUsageNoLimit;
    	this.imageUsageStart = imageUsageStart;
    	this.imageUsageEnd = imageUsageEnd;
    	this.acceptsSuggestions = acceptsSuggestions;
    	this.contentionScope = contentionScope;
    	this.contentionStart = contentionStart;
    	this.contentionEnd = contentionEnd;
    	this.informationRelease = informationRelease;
    	this.informationPlace = informationPlace;
    	this.snsUsage = snsUsage;
    	this.snsUrl = snsUrl;
    	this.workDetails = workDetails;
    	this.workPlace = workPlace;
    	this.workAddress = workAddress;
    	this.workPrefectureId = workPrefectureId;
    	this.appearanceFee = appearanceFee;
    	this.recruitmentAgeMin = recruitmentAgeMin;
    	this.recruitmentAgeMax = recruitmentAgeMax;
    	this.recruitmentNotes = recruitmentNotes;
    	this.clientPaymentType = clientPaymentType;
    	this.settlementOrderAccountType = settlementOrderAccountType;
    	this.settlementOrderPaymentType = settlementOrderPaymentType;
    	this.openFlag = openFlag;
    	this.genre = genre;
    	this.subscriberUnjougeFlag = subscriberUnjougeFlag;
    	this.subscriberUnsettlementFlag = subscriberUnsettlementFlag;
    	this.subscriberFailureFlag = subscriberFailureFlag;
    	this.offerInofferFlag = offerInofferFlag;
    	this.offerFailureFlag = offerFailureFlag;
    	this.offerUnsettlementFlag = offerUnsettlementFlag;
    	this.offerPaiedFlag = offerPaiedFlag;
    	this.jobStatusCode = setJobStatusCode(jobType, approvalStatus, recruitmentStartDatetime, recruitmentEndDatetime, selectionAnnouncement, workStartDatetime, workEndDatetime, subscriberUnjougeFlag, subscriberUnsettlementFlag, subscriberFailureFlag, offerInofferFlag, offerFailureFlag, offerUnsettlementFlag, offerPaiedFlag, reportFlag, subscriberNumber, settlementOrderStatus);
    	this.main = main;
    	this.offerType = offerType;
    	this.weatherCondition = weatherCondition;
    	this.inBadCondition = inBadCondition;
    	this.clientPreparation = clientPreparation;
    	this.clientPreparationDetail = clientPreparationDetail;
    	this.castPreparation = castPreparation;
    	this.castPreparationDetail = castPreparationDetail;
    	this.gender = gender;
    	this.movieCaption = movieCaption;
    	this.snsPostCount = snsPostCount;
    	this.snsPostCondition = snsPostCondition;
    	this.snsPostConditionDetail = snsPostConditionDetail;
    	this.competitiveExclusionLimit = competitiveExclusionLimit;
    	this.copyrightedMatterialPlaceDetail = copyrightedMatterialPlaceDetail;
		this.copyrightedMatterialLimit = copyrightedMatterialLimit;
        this.castIds = castIds;
        this.snsCheckOptionBeforePosting = snsCheckOptionBeforePosting;
        this.snsReport = snsReport;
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

    public static Integer setJobStatusCode(byte jobType, byte approvalStatus, Date recruitmentStartDatetime, Date recruitmentEndDatetime, Date selectionAnnouncement, Date workStartDatetime, Date workEndDatetime, Boolean subscriberUnjougeFlag, Boolean subscriberUnsettlementFlag, Boolean subscriberFailureFlag, Boolean offerInofferFlag, Boolean offerFailureFlag, Boolean offerUnsettlementFlag, Boolean offerPaiedFlag, Byte reportFlag, int subscriberNumber, Byte settlementOrderStatus) {
        Integer jobStatusCode = null;
        Date now = new Date();
        
        switch (approvalStatus) {
            case 0 : // 承認ステータス = 0
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DRAFT;
                break;
            case 4 : // 承認ステータス = 4
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_WITHDRAWAL;
                break;
            case 3 : // 承認ステータス = 3
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DENIAL;
                break;
            case 1 : // 承認ステータス = 1
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_APPLYING;
                break;
            case 2 : // 承認ステータス = 2
                // 古い案件で、各日付がnullの場合は「完了」と判定
                if (recruitmentStartDatetime == null || recruitmentEndDatetime == null || workStartDatetime == null || workEndDatetime == null || (jobType == 0 && selectionAnnouncement == null)) {
                    jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DONE;
                    break;
                }
                // 稼働開始日以降で、完了報告フラグ == 1
                if (now.compareTo(workStartDatetime) == 1 && reportFlag == (byte)1) {
                    jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DONE;
                    break;
                // 募集オファーの場合
                } else if (jobType == (byte)0) {
                    // 選考結果発表の翌日の日時を取得
                    Date selectionAnnouncementNextDay = DateHelper.getNextDay(selectionAnnouncement);
                    // 選考結果発表翌日を過ぎて、キャストが全員不合格または応募者が０人
                    if (now.compareTo(selectionAnnouncementNextDay) == 1 && (subscriberFailureFlag || subscriberNumber == 0)) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DONE;
                        break;
                    // 選考結果発表翌日または稼働開始時日時を過ぎて、合格キャストが未決済
                    } else if ((now.compareTo(selectionAnnouncementNextDay) == 1 || now.compareTo(workStartDatetime) == 1) && subscriberUnsettlementFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_OUTSTANDING;
                        break;
                    // 選考結果発表翌日または稼働開始時日時を過ぎて、未選考キャストあり
                    } else if ((now.compareTo(selectionAnnouncementNextDay) == 1 || now.compareTo(workStartDatetime) == 1) && subscriberUnjougeFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_NOT_DECISION;
                        break;
                    // 稼働開始日時を過ぎて、決済ステータス=1、かつ完了報告フラグ != 1
                    } else if (now.compareTo(workStartDatetime) == 1 && settlementOrderStatus != null && settlementOrderStatus == (byte)1 && reportFlag != (byte)1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_UNRATED;
                        break;
                    // 掲載終了日時を過ぎた
                    } else if (now.compareTo(recruitmentEndDatetime) == 1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_POST_EXIT;
                        break;
                    // 掲載開始日時以降で、掲載終了日時より前
                    } else if (now.compareTo(recruitmentStartDatetime) >= 0 && now.compareTo(recruitmentEndDatetime) == -1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_WANTED;
                        break;
                    // 掲載開始日時より前
                    } else if (now.compareTo(recruitmentStartDatetime) == -1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_APPROVED;
                        break;
                    } else {
                        break;
                    }
                // 指名オファーの場合
                } else {
                    // 全員が不成立の場合
                    if (offerFailureFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_FAILURE_CAST;
                        break;
                    // オファー回答期限を過ぎて、全員がオファー中（無反応）の場合
                    } else if (now.compareTo(recruitmentEndDatetime) == 1 && offerInofferFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_FAILURE_EXPIRED;
                        break;
                    // オファー回答期限または稼働開始日時を過ぎて、未決済のキャストあり
                    } else if ((now.compareTo(recruitmentEndDatetime) == 1 || now.compareTo(workStartDatetime) == 1) && offerUnsettlementFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_OUTSTANDING;
                        break;
                    // 稼働開始日時を過ぎて、成立キャストがいて、完了報告フラグが != 1
                    } else if (now.compareTo(workStartDatetime) == 1 && offerPaiedFlag && reportFlag != (byte)1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_UNRATED;
                        break;
                    // 稼働開始日時までで、承諾済みのキャストあり
                    } else if (now.compareTo(workStartDatetime) == -1 && (offerUnsettlementFlag || offerPaiedFlag)) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_CONSENT;
                        break;
                    // オファー回答期限まで
                    } else if (now.compareTo(recruitmentEndDatetime) == -1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_IN_OFFER;
                        break;
                    } else {
                        break;
                    }
                }
        }

        return jobStatusCode;
    }

    // 応募者：未判定(0)または検討中(3)がひとりでもいればtrue
    private static boolean isSubscriberUnjougeFlag(List<Subscriber> list) {
        boolean result = false;
        for (Subscriber subscriber : list) {
            if (subscriber != null && (subscriber.getSubscriberStatus() == (byte)0 || subscriber.getSubscriberStatus() == (byte)3)) {
                result = true;
                break;
            }
        }
        return result;
    }

    // 応募者：合格(2)で未決済がひとりでもいればtrue
    private static boolean isSubscriberUnsettlementFlag(List<Subscriber> list) {
        boolean result = false;
        for (Subscriber subscriber : list) {
            if (subscriber != null && subscriber.getSubscriberStatus() == (byte)2 && subscriber.getSettlementOrderId() == null) {
                result = true;
                break;
            }
        }
        return result;
    }

    // 応募者：全員が不合格(4)であればtrue
    private static boolean isSubscriberFailureFlag(List<Subscriber> list) {
        boolean result = false;
        if (list != null) {
            int count = 0;
            for (Subscriber subscriber : list) {
                if (subscriber != null && subscriber.getSubscriberStatus() == (byte)4) {
                    count++;
                }
            }
            if (list.size() == count) {
                result = true;
            }
        }
        return result;
    }

    // 指名：全員が不成立(0～5)もしくは、オファー中(6)検討中(7)の場合true
    private static boolean isOfferInofferFlag(List<Offer> list) {
        boolean result = false;
        if (list != null) {
            int count = 0;
            for (Offer offer : list) {
                if (offer != null && offer.getStatus() != null && (offer.getStatus() <= (byte)7)) {
                    count++;
                }
            }
            if (list.size() == count) {
                result = true;
            }
        }
        return result;
    }

    // 指名：全員が不合格(2,3,4)であればtrue
    private static boolean isOfferFailureFlag(List<Offer> list) {
        boolean result = false;
        if (list != null) {
            int count = 0;
            for (Offer offer : list) {
                if (offer != null && offer.getStatus() != null && (offer.getStatus() == (byte)2 || offer.getStatus() == (byte)3 || offer.getStatus() == (byte)4)) {
                    count++;
                }
            }
            if (list.size() == count) {
                result = true;
            }
        }
        return result;
    }

    // 指名：未決済(8)がひとりでもいればtrue
    private static boolean isOfferUnsettlementFlag(List<Offer> list) {
        boolean result = false;
        for (Offer offer : list) {
            if (offer != null && offer.getStatus() != null && offer.getStatus() == (byte)8) {
                result = true;
                break;
            }
        }
        return result;
    }

    // 指名：決済済(10)がひとりでもいればtrue
    private static boolean isOfferPaiedFlag(List<Offer> list) {
        boolean result = false;
        for (Offer offer : list) {
            if (offer != null && offer.getStatus() != null && offer.getStatus() == (byte)10) {
                result = true;
                break;
            }
        }
        return result;
    }
}
