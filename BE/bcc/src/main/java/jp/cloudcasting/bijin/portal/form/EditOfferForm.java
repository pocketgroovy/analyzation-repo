package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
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
public class EditOfferForm extends RecordForm<Job, JobDto> {
    public EditOfferForm() {
        super(Job.class, JobDto.class);
    }
    
    private Client client;

//    private String jobToken = RandomStringUtils.randomAlphanumeric(8);
	
    @NotEmpty
    @Length(max = Constants.Job.JOB_NAME)
    private String jobName;
    
    private byte jobType = 1;
    
    @NotEmpty
    @Length(max = Constants.Job.JOB_DETAILS)
    private String jobDetails;
    
    @Length(max = Constants.Job.URL)
    private String url;
    
    private byte approvalStatus = 1;
    
    private String approvalNotes = null;
    
    @NotNull
    private Date recruitmentStartDatetime;
    
    @NotNull
    private Date recruitmentEndDatetime;
    
//    @NotEmpty
    private String clientName;
    
    @Length(max = Constants.Job.CLIENT_DETAILS)
    private String clientDetails;
    
    @NotEmpty
    private String mainImg;
    
//    @NotEmpty
    @Length(max = Constants.Job.CATCH_COPY)
    private String catchCopy;
    
    private Date workStartDatetime;
    
    private Date workEndDatetime;
    
    private Date workMeetingDatetime;
    
    @Length(max = Constants.Job.WORK_DETAILS)
    private String workDetails;
    
    @NotEmpty
    @Length(max = Constants.Job.PLACE)
    private String workPlace;
    
    @NotEmpty   
    private String workPrefectureId;
    
    @NotEmpty
    private Integer appearanceFee;
    
    @Length(max = Constants.Job.NOTES)
    private String recruitmentNotes;
    
    @Length(max = Constants.Job.NOTES)
    private String notes;
    
    private String img1;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String img1Caption;
    
    private String img2;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String img2Caption;
    
    private String img3;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String img3Caption;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String picture1Caption;
    
    @Length(max = Constants.Job.PICTURE_CAPTION)
    private String picture2Caption;
    
    private Long copyId;
    
    //SNSのURL、ハッシュタグ
	@Length(max = Constants.Offer.URL_LENGTH)
	private String snsUrl;

	//肖像利用期間(開始)
	private Date imageUsageStart;

	//肖像利用期間(終了)
	private Date imageUsageEnd;
	
	//snsを使用するか否か
	private Byte snsUsage;
	
	//肖像権利用期間を無期限にするか否か
	private Byte imageUsageNoLimit;
	
	//競合排他
	private Boolean acceptsSuggestions;
	
	//競合範囲
	private String contentionScope;
	
	//競合期間(開始)
	private Date contentionStart;

	//競合期間(終了)
	private Date contentionEnd;
	
	//情報公開日
	private Date informationRelease;
	
	//掲載場所
	private String informationPlace;
}
