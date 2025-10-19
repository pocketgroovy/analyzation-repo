package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.JobSimple;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.RandomStringUtils;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 案件登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class DraftSaveJobForm extends RecordForm<JobSimple, JobDto> {
    public DraftSaveJobForm() {
        super(JobSimple.class, JobDto.class);
    }
    private Long id;

    private Long clientId;

    private String jobToken = RandomStringUtils.randomAlphanumeric(8);
	
    @NotEmpty(message="案件名" + ApiErrors.NOT_EMPTY)
    @Length(max = Constants.Job.JOB_NAME)
    private String jobName;
    
    private byte jobType = 0;
    
    @Length(max = Constants.Job.JOB_DETAILS)
    private String jobDetails;
    
    @Length(max = Constants.Job.URL)
    private String url;
    
    private byte approvalStatus = 0;
    
    private String approvalNotes;
    
    private Short applicantCount;
    
    private Date recruitmentStartDatetime;
    
    private Date recruitmentEndDatetime;
    
    private String clientName;
    
    @Length(max = Constants.Job.CLIENT_DETAILS)
    private String clientDetails;
    
    private String mainImg;
    
    @Length(max = Constants.Job.CATCH_COPY)
    private String catchCopy;
    
    private Date workStartDatetime;
    
    private Date workEndDatetime;
    
    private Date workMeetingDatetime;
    
    @Length(max = Constants.Job.WORK_DETAILS)
    private String workDetails;
    
    @Length(max = Constants.Job.PLACE)
    private String workPlace;

    private String workAddress;
    
    private String workPrefectureId;
    
    private Integer transportationFee;
    
    private Byte transportationFeeType;
    
    private Integer appearanceFee;

    private Byte recruitmentAgeMin;

    private Byte recruitmentAgeMax;
    
    @Length(max = Constants.Job.NOTES)
    private String recruitmentNotes;
    
    private Short passLevel = null;
    
    @Length(max = Constants.Job.NOTES)
    private String notes;

    @Length(max = Constants.Job.SELECTION_METHOD)
    private String selectionMethod;

    private Date selectionAnnouncement;
    
    private String img1;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String img1Caption;
    
    private String img2;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String img2Caption;
    
    private String img3;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String img3Caption;
    
    @Length(max = Constants.Job.FREE_QUESTION)
    private String freeQuestion1;
    
    @Length(max = Constants.Job.FREE_QUESTION)
    private String freeQuestion2;
    
    @Length(max = Constants.Job.FREE_QUESTION)
    private String freeQuestion3;
    
    @Length(max = Constants.Job.FREE_QUESTION)
    private String freeQuestion4;
    
    @Length(max = Constants.Job.FREE_QUESTION)
    private String freeQuestion5;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String picture1Caption;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String picture2Caption;
    
    @Length(max = Constants.Job.NOTES)
    private String notes2;
    
    @Length(max = Constants.Job.COMMON_STR_MAX_LENGTH)
    private String mailText;
    
    private long version;

    private Long copyId;

    private Byte openFlag;
    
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

    //契約に関する詳細
    private Byte copyrightedMatterialLimit;
    private Byte imageUsageNoLimit;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private Byte snsUsage;
    private String snsUrl;
    private Integer snsPostCount;
    private Byte snsPostCondition;
    private String snsPostConditionDetail;
    private Boolean acceptsSuggestions;
    private String contentionScope;
    private Byte competitiveExclusionLimit;
    private Date contentionStart;
    private Date contentionEnd;
    private Date informationRelease;
    private String informationPlace;
    private String copyrightedMatterialPlaceDetail;
    private Integer snsCheckOptionBeforePosting;
    private Boolean openForRecommend;
    
}
