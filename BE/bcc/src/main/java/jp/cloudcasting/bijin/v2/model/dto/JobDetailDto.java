package jp.cloudcasting.bijin.v2.model.dto;

import java.util.Date;
import java.util.List;
import lombok.Data;

@Data
public class JobDetailDto {

    private Long jobId; // job.id
    private Long clientId; // job.client_id
    private String jobName; // job.job_name
    private String main; // job.main
    private String url; // job.url
    private Integer offerType; // job.offer_type
    private Date workStartDatetime; // job.work_start_datetime
    private Date workEndDatetime; // job.work_end_datetime
    private Date workMeetingDatetime; // job.work_meeting_datetime
    private String workDetails; // job.work_details
    private Byte weatherCondition; // job.weather_condition
    private String inBadCondition; // job.in_bad_condition
    private String workPrefectureId; // job.work_prefecture_id
    private String workPlace; // job.work_place
    private String workAddress; // job.work_address
    private String clientPreparation; // job.client_preparation
    private String clientPreparationDetail; // job.client_preparation_detail
    private Byte castPreparation; // job.cast_preparation
    private String castPreparationDetail; // job.cast_preparation_detail
    private Byte snsUsage; // offer_item.sns_usage
    private Integer snsPostCount; // offer_item.sns_post_count
    private Byte snsPostCondition; // offer_item.sns_post_condition
    private String snsUrl; // offer_item.sns_url
    private String snsPostConditionDetail; // offer_item.sns_post_condition_detail
    private Byte snsCheckOptionBeforePosting; // job.sns_check_option_before_posting
    private Byte snsReport; // job.sns_report
    private Byte copyrightedMatterialLimit; // offer_item.copyrighted_matterial_limit
    private Date imageUsageStart; // offer_item.image_usage_start
    private Date imageUsageEnd; // offer_item.image_usage_end
    private Byte imageUsageNoLimit; // offer_item.image_usage_no_limit
    private String informationPlace; // offer_item.information_place
    private String copyrightedMatterialPlaceDetail; // offer_item.copyrighted_matterial_place_detail
    private Boolean acceptsSuggestions; // offer_item.accepts_suggestions
    private String contentionScope; // offer_item.contention_scope
    private Date contentionStart; // offer_item.contention_start
    private Date contentionEnd; // offer_item.contention_end
    private Date informationRelease; // offer_item.information_release
    private Integer appearanceFee; // job.appearance_fee
    private Integer applicantCount; // job.applicant_count
    private Byte gender; // job.gender
    private Byte recruitmentAgeMin; // job.recruitment_age_min
    private Byte recruitmentAgeMax; // job.recruitment_age_max
    private String recruitmentNotes; // job.recruitment_notes
    private byte jobType; // job.job_type
    private Date recruitmentStartDatetime; // job.recruitment_start_datetime
    private Date recruitmentEndDatetime; // job.recruitment_end_datetime
    private String selectionMethod; // job.selection_method
    private Date selectionAnnouncement; // job.selection_announcement
    private String jobDetails; // job.job_details
    private String mainImg; // job.main_img
    private String catchCopy; // job.catch_copy
    private String jobToken; // job.job_token
    private String img1; // job.img1
    private String img1Caption; // job.img1_caption
    private String img2; // job.img2
    private String img2Caption; // job.img2_caption
    private String img3; // job.img3
    private String img3Caption; // job.img3_caption
    private String picture1Caption; // job.picture1_caption
    private String picture2Caption; // job.picture2_caption
    private String movieCaption; // job.movie_caption
    private String freeQuestion1; // job.free_question1
    private String freeQuestion2; // job.free_question2
    private String freeQuestion3; // job.free_question3
    private String freeQuestion4; // job.free_question4
    private String freeQuestion5; // job.free_question5
    private Byte openFlag; // job.open_flag
    private Short passLevel; // job.pass_level
    private byte approvalStatus; // job.approval_status
    private String approvalNotes; // job.approval_notes
    private byte reportFlag; // job.report_flag
    private boolean unratedFlag;
    private String clientName; // job.client_name
    private String clientDetails; // job.client_details
    private Integer transportationFee; // job.transportation_fee
    private Byte transportationFeeType; // job.transportation_fee_type
    private String notes; // job.notes
    private int totalSubscriber;
    private byte recommendLevel; // job.recommend_level
    private String recommendImg; // job.recommend_img
    private Byte setLimit; // job.set_limit
    private List<String> showAgencyList;
    private Iterable<Integer> tagNotPublicList;
}
