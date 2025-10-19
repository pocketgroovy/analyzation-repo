package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@ToString
public class JobCsvDto {
    private long id;
    private String jobToken;
    private String jobName;
    private byte jobType;
    private String jobDetails;
    private String url;
    private byte approvalStatus;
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
    private Date registerDatetime;
    private Date settlementOrderDate;
    private ClientDto client;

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
    
    private Byte openFlag;

    private int passedCount; //合格
    private int underReviewCount; //検討中
    private int failureCount; //不合格
    private int undeterminedCount; //未判定

    public JobCsvDto(Job job) {
        this(
                job.getId(),
                BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
                job.getJobName(),
                job.getJobType(),
                job.getJobDetails(),
                job.getUrl(),
                job.getApprovalStatus(),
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
                job.getRegisterDatetime(),
                !ListUtils.isEmpty(job.getSettlementOrders()) ? job.getSettlementOrders().iterator().next().getTransactionDatetime() : null,
                job.getClient() != null ? new ClientDto(job.getClient()) : null,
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
                job.getOpenFlag(),
                countSubscriberStatus(job.getSubscribers(), (byte)2),
                countSubscriberStatus(job.getSubscribers(), (byte)3),
                countSubscriberStatus(job.getSubscribers(), (byte)4),
                countSubscriberStatus(job.getSubscribers(), (byte)0)
        );
    }
    
    public String getOpenFlagString() {
    		if (this.openFlag == null) {
    			return "";
    		} else if (this.openFlag == 0) {
    			return "非公開";
    		} else if (this.openFlag == 1) {
    			return "公開";
    		} else {
    			return "";
    		}
    }

    private static int countSubscriberStatus(List<Subscriber> subscribers, byte status) {
    	int count = 0;
    	for (Subscriber subscriber : subscribers) {
    		if (subscriber.getSubscriberStatus() == status) {
    			count++;
    		}
    	}
    	return count;
    }
}
