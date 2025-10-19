package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.dto.OfferItemDto;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.TaxUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.Date;
import java.util.List;

/**
 * 案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobsForModelDto {
	private String jobId;
	private long version;
	private String jobToken;
	private String jobName;
	private byte jobType;
	private String jobDetails;
	private String url;
	private byte approvalStatus;
	private String approvalNotes;
	private long clientId;
	private String clientName;
	private String clientDetails;
	private Short applicantCount;
	private Date recruitmentStartDatetime;
	private Date recruitmentEndDatetime;
	private String mainImg;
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
	private boolean canApply;
	private Byte settlementOrderStatus;
	private Date registerDatetime;

	private OfferItemDto offerItem;
    private byte recommendLevel;
    private String recommendImg;
    

    private List<UpdateFeeDto> addFeeList;
    
    //========追加項目
    private Byte openFlag;
    private String genre;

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
    // hblab add 25/02/2021
    private byte auditionFlag;
    private byte auditionExternalLinkFlag;
	// end hblab add 25/02/2021

	private Byte snsCheckOptionBeforePosting;

	private Byte snsReport;


	public JobsForModelDto(Job job) {
		this.jobId = BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()) ;
		this.version = job.getVersion() ;
		this.jobToken = BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()) ;
		this.jobName = job.getJobName() ;
		this.jobType = job.getJobType() ;
		this.jobDetails = job.getJobDetails() ;
		this.url = job.getUrl() ;
		this.approvalStatus = job.getApprovalStatus() ;
		this.approvalNotes = job.getApprovalNotes() ;
		this.clientId = job.getClientId() ;
		this.clientName = job.getClientName() ;
		this.clientDetails = job.getClientDetails() ;
		this.applicantCount = job.getApplicantCount() ;
		this.recruitmentStartDatetime = job.getRecruitmentStartDatetime() ;
		this.recruitmentEndDatetime = job.getRecruitmentEndDatetime() ;
		this.mainImg = job.getMainImg() ;
		this.catchCopy = job.getCatchCopy() ;
		this.workStartDatetime = job.getWorkStartDatetime() ;
		this.workEndDatetime = job.getWorkEndDatetime() ;
		this.workMeetingDatetime = job.getWorkMeetingDatetime() ;
		this.workDetails = job.getWorkDetails() ;
		this.workPlace = job.getWorkPlace() ;
		this.workAddress = job.getWorkAddress() ;
		this.workPrefectureId = job.getWorkPrefectureId() ;
		this.transportationFee = job.getTransportationFee() ;
		this.transportationFeeType = job.getTransportationFeeType() ;
		this.appearanceFee = job.getAppearanceFee() ;
		this.recruitmentAgeMin = job.getRecruitmentAgeMin() ;
		this.recruitmentAgeMax = job.getRecruitmentAgeMax() ;
		this.recruitmentNotes = job.getRecruitmentNotes() ;
		this.passLevel = job.getPassLevel() ;
		this.notes = job.getNotes() ;
		this.selectionMethod = job.getSelectionMethod() ;
		this.selectionAnnouncement = job.getSelectionAnnouncement() ;
		this.img1 = job.getImg1() ;
		this.img1Caption = job.getImg1Caption() ;
		this.img2 = job.getImg2() ;
		this.img2Caption = job.getImg2Caption() ;
		this.img3 = job.getImg3() ;
		this.img3Caption = job.getImg3Caption() ;
		this.freeQuestion1 = job.getFreeQuestion1() ;
		this.freeQuestion2 = job.getFreeQuestion2() ;
		this.freeQuestion3 = job.getFreeQuestion3() ;
		this.freeQuestion4 = job.getFreeQuestion4() ;
		this.freeQuestion5 = job.getFreeQuestion5() ;
		this.picture1Caption = job.getPicture1Caption() ;
		this.picture2Caption = job.getPicture2Caption() ;
		this.notes2 = job.getNotes2() ;
		this.canApply = false ;
		this.settlementOrderStatus = !ListUtils.isEmpty(job.getSettlementOrders())
				? job.getSettlementOrders().stream().findFirst().get().getStatus()
				: null ;
		this.registerDatetime = job.getRegisterDatetime() ;

		this.offerItem = job.getOfferItem() != null
				? new OfferItemDto(job.getOfferItem())
				: null ;
		this.recommendLevel = job.getRecommendLevel() ;
		this.recommendImg = job.getRecommendImg() ;


		this.addFeeList = null ;

		//========追加項目
		this.openFlag = job.getOpenFlag() ;
		this.genre = job.getGenre() ;

		// step1 at creating a job
		this.main = job.getMain() ;
		this.offerType = job.getOfferType() ;

		// step2 at creating a job
		this.weatherCondition = job.getWeatherCondition() ;
		this.inBadCondition = job.getInBadCondition() ;
		this.clientPreparation = job.getClientPreparation() ;
		this.clientPreparationDetail = job.getClientPreparationDetail() ;
		this.castPreparation = job.getCastPreparation() ;
		this.castPreparationDetail = job.getCastPreparationDetail() ;
		this.gender = job.getGender() ;
		this.movieCaption = job.getMovieCaption() ;
		// hblab add 25/02/2021
		this.auditionFlag = job.getJobType() ;
		this.auditionExternalLinkFlag = job.getJobType() ;
		// end hblab add 25/02/2021

		this.snsCheckOptionBeforePosting = job.getSnsCheckOptionBeforePosting() ;

		this.snsReport = job.getSnsReport() ;
		;
	}

	public JobsForModelDto(Job job, boolean canApply) {
		this(job);
		this.canApply = canApply;
	}
}
