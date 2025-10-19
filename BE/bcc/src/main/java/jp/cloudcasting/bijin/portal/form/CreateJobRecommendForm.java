package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.JobSimple;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import lombok.*;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 過去案件コピーフォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateJobRecommendForm extends RecordForm<JobSimple, JobDto> {
    public CreateJobRecommendForm() { super(JobSimple.class, JobDto.class); }

    public CreateJobRecommendForm(JobSimple src) {
        this();

        clientId = src.getClientId();
        jobName = src.getJobName();

        jobDetails = src.getJobDetails();
        applicantCount = src.getApplicantCount();

        clientName = src.getClientName();
        clientDetails = src.getClientDetails();
        catchCopy = src.getCatchCopy();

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

        freeQuestion1 = src.getFreeQuestion1();
        freeQuestion2 = src.getFreeQuestion2();
        freeQuestion3 = src.getFreeQuestion3();
        freeQuestion4 = src.getFreeQuestion4();
        freeQuestion5 = src.getFreeQuestion5();

        notes2 = src.getNotes2();
        mailText = src.getMailText();

        url = src.getUrl();
        genre = src.getGenre();
        showAgencies = src.getShowAgencies();
        main = src.getMain();
        offerType = src.getOfferType();

        clientPreparation = src.getClientPreparation();
        clientPreparationDetail = src.getClientPreparationDetail();
        castPreparation = src.getCastPreparation();
        castPreparationDetail = src.getCastPreparationDetail();
        gender = src.getGender();
        movie = src.getMovieCaption();

        //OfferItem
        copyrightedMatterialLimit = src.getOfferItem().getCopyrightedMatterialLimit();
        imageUsageNoLimit = src.getOfferItem().getImageUsageNoLimit();

        snsUsage = src.getOfferItem().getSnsUsage();
        snsUrl = src.getOfferItem().getSnsUrl();
        snsPostCount = src.getOfferItem().getSnsPostCount();
        snsPostCondition = src.getOfferItem().getSnsPostCondition();
        snsPostConditionDetail = src.getOfferItem().getSnsPostConditionDetail();
        acceptsSuggestions = src.getOfferItem().getAcceptsSuggestions();
        contentionScope = src.getOfferItem().getContentionScope();
        competitiveExclusionLimit = src.getOfferItem().getCompetitiveExclusionLimit();

        informationPlace = src.getOfferItem().getInformationPlace();
        copyrightedMatterialPlaceDetail = src.getOfferItem().getCopyrightedMatterialPlaceDetail();
        mainImg = src.getMainImg();
        jobType = src.getJobType();
        workStartDatetime = src.getWorkStartDatetime();
        workEndDatetime = src.getWorkEndDatetime();
        workMeetingDatetime = src.getWorkMeetingDatetime();

        recruitmentStartDatetime = src.getRecruitmentStartDatetime();
        recruitmentEndDatetime = src.getRecruitmentEndDatetime();
        selectionAnnouncement = src.getSelectionAnnouncement();
        img1Caption = src.getImg1Caption();
        img2Caption = src.getImg2Caption();
        img3Caption = src.getImg3Caption();
        picture1Caption = src.getPicture1Caption();
        picture2Caption = src.getPicture2Caption();
        registerAccountId = src.getRegisterAccountId();
        registerDatetime = src.getRegisterDatetime();
        recommendImg = src.getRecommendImg();
        recommendDatetime = src.getRecommendRegisterDatetime();
        weatherCondition = src.getWeatherCondition();
        inBadCondition = src.getInBadCondition();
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
    private Short passLevel = null;
    private String notes;
    private String selectionMethod;
    private String auditionPlace;
    private String img1;
    private String img2;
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
    private List<Long> castIds = new ArrayList<>();
    private String mainImg;

    //契約に関する詳細(OfferItem)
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
    private String img1Caption;
    private String img2Caption;
    private String img3;
    private String img3Caption;
    private String picture1Caption;
    private String picture2Caption;
    private long registerAccountId;
    private Date registerDatetime;

    private String recommendImg;
    private Date recommendDatetime;


    // step2 at creating a job
    private Byte weatherCondition;
    private String inBadCondition;
}
