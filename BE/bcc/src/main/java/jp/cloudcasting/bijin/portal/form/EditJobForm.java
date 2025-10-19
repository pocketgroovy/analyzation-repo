package jp.cloudcasting.bijin.portal.form;


import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;

/**
 * 案件編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditJobForm extends RecordForm<Job, JobDto> {
    private static byte APPROVED = 2;
    private static byte AWAITING_APPROVAL = 1;

    public EditJobForm() {
        super(Job.class, JobDto.class);
    }

    public EditJobForm(Job src) {
        this();

        id = src.getId();
        jobName = src.getJobName();
        jobDetails = src.getJobDetails();
        url = src.getUrl();
        approvalStatus = src.getApprovalStatus() == APPROVED ? AWAITING_APPROVAL : src.getApprovalStatus();
        applicantCount = src.getApplicantCount();
        recruitmentStartDatetime = src.getRecruitmentStartDatetime();
        recruitmentEndDatetime = src.getRecruitmentEndDatetime();
        clientName = src.getClientName();
        clientDetails = src.getClientDetails();
        mainImg = src.getMainImg();
        catchCopy = src.getCatchCopy();
        workStartDatetime = src.getWorkStartDatetime();
        workEndDatetime = src.getWorkEndDatetime();
        workMeetingDatetime = src.getWorkMeetingDatetime();
        workDetails = src.getWorkDetails();
        workPlace = src.getWorkPlace();
        workAddress = src.getWorkAddress();
        workPrefectureId = src.getWorkPrefectureId();
        transportationFee = src.getTransportationFee();
        transportationFeeType = src.getTransportationFeeType();
        appearanceFee = src.getAppearanceFee();
        recruitmentAgeMin = src.getRecruitmentAgeMin();
        recruitmentAgeMax = src.getRecruitmentAgeMax();
        recruitmentNotes = src.getRecruitmentNotes();
        notes = src.getNotes();
        selectionMethod = src.getSelectionMethod();
        selectionAnnouncement = src.getSelectionAnnouncement();
        img1 = src.getImg1();
        img1Caption = src.getImg1Caption();
        img2 = src.getImg2();
        img2Caption = src.getImg2Caption();
        img3 = src.getImg3();
        img3Caption = src.getImg3Caption();
        freeQuestion1 = src.getFreeQuestion1();
        freeQuestion2 = src.getFreeQuestion2();
        freeQuestion3 = src.getFreeQuestion3();
        freeQuestion4 = src.getFreeQuestion4();
        freeQuestion5 = src.getFreeQuestion5();
        picture1Caption = src.getPicture1Caption();
        picture2Caption = src.getPicture2Caption();
        notes2 = src.getNotes2();
        mailText = src.getMailText();
        version = src.getVersion();
        openFlag = src.getOpenFlag();
    }
    
    public JobDto saveEntity(final Job entity, final JpaRepository repository) {
    	
    	if(workStartDatetime == null){
			entity.setWorkStartDatetime(null);
		}
		if(workEndDatetime == null){
			entity.setWorkEndDatetime(null);
		}
		if(workMeetingDatetime == null){
			entity.setWorkMeetingDatetime(null);
		}
		if(transportationFee == null){
			entity.setTransportationFee(null);
		}
		if(appearanceFee == null){
			entity.setAppearanceFee(null);
		}
		return super.saveEntity(entity, repository);
    }
    

    private Long id;
    
    @Length(max = Constants.Job.JOB_NAME)
    private String jobName;
    
    @Length(max = Constants.Job.JOB_DETAILS)
    private String jobDetails;
    
    @Length(max = Constants.Job.URL)
    private String url;
    
    private byte approvalStatus;
    
    private short applicantCount;
    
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
    
    private byte transportationFeeType;
    
    private Integer appearanceFee;
    
    private byte recruitmentAgeMin;
    
    private byte recruitmentAgeMax;
    
    @Length(max = Constants.Job.NOTES)
    private String recruitmentNotes;
    
    @Length(max = Constants.Job.NOTES)
    private String notes;
    
    @Length(max = Constants.Job.SELECTION_METHOD)
    private String selectionMethod;
    
    private Date selectionAnnouncement;
    
    private String img1;
    
    @Length(max = Constants.Job.IMG_CAPTION)
    private String img1Caption;
    
    private String img2;
    
    @Length(max = Constants.Job.IMG_CAPTION)
    private String img2Caption;
    
    private String img3;
    
    @Length(max = Constants.Job.IMG_CAPTION)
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
    
    private Long version;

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
    private Byte openFlag;
    private Integer snsCheckOptionBeforePosting;
    private Boolean openForRecommend;
}
