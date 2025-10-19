package jp.cloudcasting.bijin.portal.form;


import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

/**
 * 案件編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminEditJobForm extends RecordForm<Job, JobDto> {
    public AdminEditJobForm() {
        super(Job.class, JobDto.class);
    }

    public AdminEditJobForm(Job src) {
        this();

        id = src.getId();
        approvalStatus = src.getApprovalStatus();
        approvalNotes = src.getApprovalNotes();
        passLevel = src.getPassLevel();
        version = src.getVersion();
        jobName = src.getJobName();
        clientId = src.getClientId();
        jobDetails = src.getJobDetails();
        url = src.getUrl();
        applicantCount = src.getApplicantCount();
        recruitmentStartDatetime = src.getRecruitmentStartDatetime();
        recruitmentEndDatetime = src.getRecruitmentEndDatetime();
        clientName = src.getClientName();
        clientDetails = src.getClientDetails();
        catchCopy = src.getCatchCopy();
        jobCatchCopy = src.getJobCatchCopy();
        workStartDatetime = src.getWorkStartDatetime();
        workEndDatetime = src.getWorkEndDatetime();
        workMeetingDatetime = src.getWorkMeetingDatetime();
        workDetails = src.getWorkDetails();
        workPlace = src.getWorkPlace();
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
        img1Caption = src.getImg1Caption();
        img2Caption = src.getImg2Caption();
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
        recommendLevel = src.getRecommendLevel();
        recommendImg = src.getRecommendImg();
        recommendRegisterDatetime = src.getRecommendRegisterDatetime();
        genre = src.getGenre();
        setLimit = src.getSetLimit();
        showAgencies = src.getShowAgencies();
        snsCheckOptionBeforePosting = src.getSnsCheckOptionBeforePosting();
        snsReport = src.getSnsReport();
        serviceCastFee = src.getServiceCastFee();
        testFlg = src.getTestFlg();
    }
    
    private Long id;
    
    private byte approvalStatus;
    
    @Length(max = Constants.Job.COMMON_STR_MAX_LENGTH)
    private String approvalNotes;
    
    private Short passLevel;
    
    private Long version;
    
    @Length(max = Constants.Job.JOB_NAME)
    private String jobName;

    private Long clientId;
    
    @Length(max = Constants.Job.JOB_DETAILS)
    private String jobDetails;
    
    @Length(max = Constants.Job.URL)
    private String url;
    
    private short applicantCount;
    
    private Date recruitmentStartDatetime;
    
    private Date recruitmentEndDatetime;
    
    private String clientName;
    
    @Length(max = Constants.Job.CLIENT_DETAILS)
    private String clientDetails;
    
    private String mainImg;
    
    @Length(max = Constants.Job.CATCH_COPY)
    private String catchCopy;

    @Length(max = Constants.Job.CATCH_COPY)
    private String jobCatchCopy;
    
    private Date workStartDatetime;
    
    private Date workEndDatetime;
    
    private Date workMeetingDatetime;
    
    @Length(max = Constants.Job.WORK_DETAILS)
    private String workDetails;
    
    @Length(max = Constants.Job.PLACE)
    private String workPlace;
    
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
    
    private Byte recommendLevel;
    
    private String recommendImg;
    
    private Date recommendRegisterDatetime;
    
    private String genre;
    private Byte setLimit;
    private String showAgencies;

    /*
    private Boolean imageUsageNoLimit;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private Byte snsUsage;
    private String snsUrl;
    private Boolean acceptsSuggestions;
    private String contentionScope;
    private Date contentionStart;
    private Date contentionEnd;
    private Date informationRelease;
    private String informationPlace;
    */
    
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

    private String workAddress;
    private String settlementCompleteAutoMessage;

    //HBLAB 20210301 Add new params to form
    private Byte auditionFlag;
    private Byte auditionExternalLinkFlag;
    private Long[] tagNotPublicList;
    private Byte serviceCastFeeFlag;
    private Float serviceCastFee;

    private Byte snsCheckOptionBeforePosting;
    private Byte snsReport;
    private Boolean openForRecommend;
    private Byte testFlg;
}
