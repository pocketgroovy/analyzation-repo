package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.JobTemplate;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobTemplateDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminCreateJobTemplateForm extends RecordForm<JobTemplate, JobTemplateDto> {
    public AdminCreateJobTemplateForm() {
        super(JobTemplate.class, JobTemplateDto.class);
    }

    @Length(max = Constants.Job.JOB_NAME)
    private String templateName;

    @Length(max = Constants.Job.JOB_NAME)
    private String jobName;

    @Length(max = Constants.Job.JOB_DETAILS)
    private String jobDetails;

    private String mainImg;

    @Length(max = Constants.Job.CATCH_COPY)
    private String catchCopy;

    @Length(max = Constants.Job.URL)
    private String url;

    private short applicantCount;

    @Length(max = Constants.Job.WORK_DETAILS)
    private String workDetails;

    @Length(max = Constants.Job.PLACE)
    private String workPlace;

    private String workPrefectureId;

    private Byte recruitmentAgeMin;

    private Byte recruitmentAgeMax;

    @Length(max = Constants.Job.NOTES)
    private String recruitmentNotes;

    @Length(max = Constants.Job.SELECTION_METHOD)
    private String selectionMethod;

    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String picture1Caption;

    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String picture2Caption;

    @Length(max = Constants.Job.MOVIE_CAPTION)
    private String movieCaption;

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

    // 契約に関する詳細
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

    private String workAddress;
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
    private Byte ccTemplateCheck; // 0:Unchecked; 1:Checked
    private Integer[] checkedAllianceIds;

}
