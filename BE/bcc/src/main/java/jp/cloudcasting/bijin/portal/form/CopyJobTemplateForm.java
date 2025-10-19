package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.JobSimple;
import jp.cloudcasting.bijin.common.entity.JobTemplate;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import lombok.*;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.Date;

/**
 * 過去案件コピーフォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CopyJobTemplateForm extends RecordForm<JobSimple, JobDto> {
    public CopyJobTemplateForm() {
        super(JobSimple.class, JobDto.class);
    }

    public CopyJobTemplateForm(JobTemplate src, byte jobType) {
        this();
        jobName = src.getJobName();
        jobDetails = src.getJobDetails();
        if (jobType == (byte) 0) applicantCount = src.getApplicantCount();
        workDetails = src.getWorkDetails();
        workPlace = src.getWorkPlace();
        workAddress = src.getWorkAddress();
        workPrefectureId = src.getWorkPrefectureId();
        if (jobType == (byte) 0) recruitmentAgeMin = src.getRecruitmentAgeMin();
        if (jobType == (byte) 0) recruitmentAgeMax = src.getRecruitmentAgeMax();
        if (jobType == (byte) 0) recruitmentNotes = src.getRecruitmentNotes();
        if (jobType == (byte) 0) selectionMethod = src.getSelectionMethod();
        weatherCondition = src.getWeatherCondition();
        inBadCondition = src.getInBadCondition();
        if (jobType == (byte) 0) movieCaption = src.getMovieCaption();
        if (jobType == (byte) 0) freeQuestion1 = src.getFreeQuestion1();
        if (jobType == (byte) 0) freeQuestion2 = src.getFreeQuestion2();
        if (jobType == (byte) 0) freeQuestion3 = src.getFreeQuestion3();
        if (jobType == (byte) 0) freeQuestion4 = src.getFreeQuestion4();
        if (jobType == (byte) 0) freeQuestion5 = src.getFreeQuestion5();
        url = src.getUrl();
        main = src.getMain();
        offerType = src.getOfferType();
        clientPreparation = src.getClientPreparation();
        clientPreparationDetail = src.getClientPreparationDetail();
        castPreparation = src.getCastPreparation();
        castPreparationDetail = src.getCastPreparationDetail();
        if (jobType == (byte) 0) gender = src.getGender();
        copyrightedMatterialLimit = src.getCopyrightedMatterialLimit();
        imageUsageNoLimit = src.getImageUsageNoLimit();
        snsUsage = src.getSnsUsage();
        snsUrl = src.getSnsUrl();
        snsPostCount = src.getSnsPostCount();
        snsPostCondition = src.getSnsPostCondition();
        snsPostConditionDetail = src.getSnsPostConditionDetail();
        acceptsSuggestions = src.getAcceptsSuggestions();
        contentionScope = src.getContentionScope();
        competitiveExclusionLimit = src.getCompetitiveExclusionLimit();
        informationPlace = src.getInformationPlace();
        copyrightedMatterialPlaceDetail = src.getCopyrightedMatterialPlaceDetail();
        recruitmentStartDatetime = src.getRecruitmentStartDatetime();
        recruitmentEndDatetime = src.getRecruitmentEndDatetime();
        if (jobType == (byte) 0) selectionAnnouncement = src.getSelectionAnnouncement();
        workStartDatetime = src.getWorkStartDatetime();
        workEndDatetime = src.getWorkEndDatetime();
        workMeetingDatetime = src.getWorkMeetingDatetime();
        appearanceFee = src.getAppearanceFee();
        imageUsageStart = src.getImageUsageStart();
        imageUsageEnd = src.getImageUsageEnd();
        contentionStart = src.getContentionStart();
        contentionEnd = src.getContentionEnd();
        informationRelease = src.getInformationRelease();
        if (jobType == (byte) 0) picture1Caption = src.getPicture1Caption();
        if (jobType == (byte) 0) picture2Caption = src.getPicture2Caption();
        mainImg = src.getMainImg();
        catchCopy = src.getCatchCopy();

    }

    private Long clientId;
    private String jobToken = RandomStringUtils.randomAlphanumeric(8);
    private String jobName;
    private Byte jobType;
    private String jobDetails;
    private byte approvalStatus = 0;
    private String approvalNotes = null;
    private Short applicantCount;
    private String clientName;
    private String clientDetails;
    private String catchCopy;
    private String workDetails;
    private String workPlace;
    private String workAddress;
    private String workPrefectureId;
    private Byte recruitmentAgeMin;
    private Byte recruitmentAgeMax;
    private String recruitmentNotes;
    private Short passLevel = null;
    private String notes;
    private String selectionMethod;
    private String auditionPlace;
    private Byte weatherCondition;
    private String inBadCondition;
    private String movieCaption;
    private String freeQuestion1;
    private String freeQuestion2;
    private String freeQuestion3;
    private String freeQuestion4;
    private String freeQuestion5;
    private String notes2;
    private String mailText;
    private long version = 0;
    private String url;
    private byte reportFlag = 0;
    private byte recommendLevel = 0;
    private byte openFlag = 1;
    private String genre;
    private byte setLimit = 0;
    private String showAgencies;
    private String main;
    private int offerType;
    private String clientPreparation;
    private String clientPreparationDetail;
    private Byte castPreparation;
    private String castPreparationDetail;
    private Byte gender;
    private String movie;
    private Byte copyrightedMatterialLimit;
    private Byte imageUsageNoLimit;
    private Byte snsUsage;
    private String snsUrl;
    private Integer snsPostCount;
    private Byte snsPostCondition;
    private String snsPostConditionDetail;
    private Boolean acceptsSuggestions;
    private String contentionScope;
    private Byte competitiveExclusionLimit;
    private String informationPlace;
    private String copyrightedMatterialPlaceDetail;
    private Date recruitmentStartDatetime;
    private Date recruitmentEndDatetime;
    private Date selectionAnnouncement;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Date workMeetingDatetime;
    private Integer transportationFee;
    private Byte transportationFeeType;
    private Integer appearanceFee;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private Date contentionStart;
    private Date contentionEnd;
    private Date informationRelease;
    private String picture1Caption;
    private String picture2Caption;
    private String mainImg;

}
