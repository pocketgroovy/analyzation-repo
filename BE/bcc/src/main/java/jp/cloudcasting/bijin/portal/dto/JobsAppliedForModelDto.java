package jp.cloudcasting.bijin.portal.dto;

import java.math.BigInteger;
import java.util.Date;

import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 応募者 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobsAppliedForModelDto {
	private Long subscriberId;
    private long version;
    private String profileCode;
    private byte subscriberStatus;
    private String subscriberStatusText;
    private String jobId;
    private String jobToken;
    private String jobName;
    private String jobDetails;
    private short applicantCount;
    private Date recruitmentStartDatetime;
    private Date recruitmentEndDatetime;
    private String clientName;
    private String clientDetails;
    private String mainImg;
    private String catchCopy;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Date workMeetingDatetime;
    private String workDetails;
    private String workPlace;
    private String workPrefectureId;
    private Integer transportationFee;
    private byte transportationFeeType;
    private Integer appearanceFee;
    private byte recruitmentAgeMin;
    private byte recruitmentAgeMax;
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

	public JobsAppliedForModelDto(Subscriber subscriber) {
	
		this(
				subscriber.getId(),
				subscriber.getVersion(),
				subscriber.getProfileCode(),
				subscriber.getSubscriberStatus(),
				subscriber.getSubscriberStatusText(),
				BigIntObfuscator.obfuscateForJobId(subscriber.getJob().getId(), subscriber.getJob().getJobType()),
				subscriber.getJob().getJobToken(),
				subscriber.getJob().getJobName(),
				subscriber.getJob().getJobDetails(),
				subscriber.getJob().getApplicantCount(),
				subscriber.getJob().getRecruitmentStartDatetime(),
				subscriber.getJob().getRecruitmentEndDatetime(),
				subscriber.getJob().getClientName(),
				subscriber.getJob().getClientDetails(),
				subscriber.getJob().getMainImg(),
				subscriber.getJob().getCatchCopy(),
				subscriber.getJob().getWorkStartDatetime(),
				subscriber.getJob().getWorkEndDatetime(),
				subscriber.getJob().getWorkMeetingDatetime(),
				subscriber.getJob().getWorkDetails(),
				subscriber.getJob().getWorkPlace(),
				subscriber.getJob().getWorkPrefectureId(),
				subscriber.getJob().getTransportationFee(),
				subscriber.getJob().getTransportationFeeType(),
				subscriber.getJob().getAppearanceFee(),
				subscriber.getJob().getRecruitmentAgeMin(),
				subscriber.getJob().getRecruitmentAgeMax(),
				subscriber.getJob().getRecruitmentNotes(),
				subscriber.getJob().getPassLevel(),
				subscriber.getJob().getNotes(),
				subscriber.getJob().getSelectionMethod(),
				subscriber.getJob().getSelectionAnnouncement(),
				subscriber.getJob().getImg1(),
				subscriber.getJob().getImg1Caption(),
				subscriber.getJob().getImg2(),
				subscriber.getJob().getImg2Caption(),
				subscriber.getJob().getImg3(),
				subscriber.getJob().getImg3Caption(),
				subscriber.getJob().getFreeQuestion1(),
				subscriber.getJob().getFreeQuestion2(),
				subscriber.getJob().getFreeQuestion3(),
				subscriber.getJob().getFreeQuestion4(),
				subscriber.getJob().getFreeQuestion5(),
				subscriber.getJob().getPicture1Caption(),
				subscriber.getJob().getPicture2Caption(),
				subscriber.getJob().getNotes2()
				
		);
		
	}
	
}
