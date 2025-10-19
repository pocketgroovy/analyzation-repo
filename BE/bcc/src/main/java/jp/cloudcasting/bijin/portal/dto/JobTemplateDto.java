package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.JobTemplate;
import jp.cloudcasting.bijin.portal.Constants;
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

@Data
@AllArgsConstructor
@ToString
public class JobTemplateDto {

    private Long id;
    private long version;
    private String templateName;
    private String jobName;
    private String jobDetails;
    private String url;
    private Short applicantCount;
    private String workDetails;
    private String workPlace;
    private String workAddress;
    private String workPrefectureId;
    private Byte recruitmentAgeMin;
    private Byte recruitmentAgeMax;
    private String recruitmentNotes;
    private String selectionMethod;
    private String picture1Caption;
    private String picture2Caption;
    private Date registerDatetime;
    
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
    private Integer appearanceFee;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private Date contentionStart;
    private Date contentionEnd;
    private Date informationRelease;
    private Boolean special;
    private Integer orderNum;
    private String mainImg;
    private String catchCopy;
    private String movieCaption;
    private String freeQuestion1;
    private String freeQuestion2;
    private String freeQuestion3;
    private String freeQuestion4;
    private String freeQuestion5;

    public JobTemplateDto(JobTemplate jobTemplate) {
        this(
                jobTemplate.getId(), 
                jobTemplate.getVersion(), 
                jobTemplate.getTemplateName(), 
                jobTemplate.getJobName(), 
                jobTemplate.getJobDetails(), 
                jobTemplate.getUrl(), 
                jobTemplate.getApplicantCount(),
                jobTemplate.getWorkDetails(), 
                jobTemplate.getWorkPlace(),
                jobTemplate.getWorkAddress(),
                jobTemplate.getWorkPrefectureId(), 
                jobTemplate.getRecruitmentAgeMin(), 
                jobTemplate.getRecruitmentAgeMax(),
                jobTemplate.getRecruitmentNotes(), 
                jobTemplate.getSelectionMethod(),
                jobTemplate.getPicture1Caption(), 
                jobTemplate.getPicture2Caption(), 
                jobTemplate.getRegisterDatetime(), 
                jobTemplate.getMain(),
                jobTemplate.getOfferType(),
                jobTemplate.getWeatherCondition(),
                jobTemplate.getInBadCondition(),
                jobTemplate.getClientPreparation(),
                jobTemplate.getClientPreparationDetail(),
                jobTemplate.getCastPreparation(),
                jobTemplate.getCastPreparationDetail(),
                jobTemplate.getGender(),
				jobTemplate.getCopyrightedMatterialLimit(),
                jobTemplate.getImageUsageNoLimit(),
                jobTemplate.getSnsUsage(),
                jobTemplate.getSnsUrl(),
                jobTemplate.getSnsPostCount(),
                jobTemplate.getSnsPostCondition(),
                jobTemplate.getSnsPostConditionDetail(),
                jobTemplate.getAcceptsSuggestions(),
                jobTemplate.getContentionScope(),
                jobTemplate.getCompetitiveExclusionLimit(),
                jobTemplate.getInformationPlace(),
                jobTemplate.getCopyrightedMatterialPlaceDetail(),
                jobTemplate.getRecruitmentStartDatetime(),
                jobTemplate.getRecruitmentEndDatetime(),
                jobTemplate.getSelectionAnnouncement(),
                jobTemplate.getWorkStartDatetime(),
                jobTemplate.getWorkEndDatetime(),
                jobTemplate.getWorkMeetingDatetime(),
                jobTemplate.getAppearanceFee(),
                jobTemplate.getImageUsageStart(),
                jobTemplate.getImageUsageEnd(),
                jobTemplate.getContentionStart(),
                jobTemplate.getContentionEnd(),
                jobTemplate.getInformationRelease(),
                jobTemplate.getSpecial(),
                jobTemplate.getOrderNum(),
                jobTemplate.getMainImg(),
                jobTemplate.getCatchCopy(),
                jobTemplate.getMovieCaption(),
                jobTemplate.getFreeQuestion1(),
                jobTemplate.getFreeQuestion2(),
                jobTemplate.getFreeQuestion3(),
                jobTemplate.getFreeQuestion4(),
                jobTemplate.getFreeQuestion5()
            );
    }

}
