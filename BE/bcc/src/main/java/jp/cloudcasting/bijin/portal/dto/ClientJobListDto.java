package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.helper.DateHelper;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * 案件一覧 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientJobListDto {

    private long id;
    private long version;
    private String jobToken;
    private String token;
    private String jobName;
    private byte jobType;
    private byte approvalStatus;
    private Short applicantCount;
    private Date recruitmentStartDatetime;
    private Date recruitmentEndDatetime;
    private String mainImg;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private String workPrefectureId;
    private Short passLevel;
    private Date selectionAnnouncement;
    private Date registerDatetime;
    private long clientId;
    private int subscriberNumber;
    private Byte settlementOrderStatus;
    private Date settlementOrderDate;
    private Boolean hasUnReadMessage;
    private Byte clientPaymentType;
    private Byte clientAccountType;
    private Byte reportFlag;
    private byte recommendLevel;
    private String recommendImg;
    private Date recommendDatetime;
    private Byte openFlag;
    
    // subscriberにひとりでも「未判定」のキャストがいればtrue
    private Boolean subscriberUnjougeFlag;
    // subscriberにひとりでも「合格」かつ「未決済」のキャストがいればtrue
    private Boolean subscriberUnsettlementFlag;
    // subscriberが全員「不合格」であればtrue
    private Boolean subscriberFailureFlag;
    // offerのキャストが全員「オファー中」か「検討中」の場合true
    private Boolean offerInofferFlag;
    // offerのキャスト全員が「不合格」の場合true
    private Boolean offerFailureFlag;
    // offerにひとりでも「検討中（cast側OK）」のキャストがいればtrue
    private Boolean offerUnsettlementFlag;
    // offerにひとりでも「成立（決済済）」のキャストがいればtrue
    private Boolean offerPaiedFlag;

    // 画面表示用の案件ステータスコード
    private Integer jobStatusCode;

    private String main;
    private Integer offerType;
    private Integer appearanceFee;
    private String jobDetails;
    private Integer countCastRecommend;

    // クライアント案件一覧
    public ClientJobListDto(
    		long id, 
            long version,
            long clientId,
    		String jobToken, 
    		String token,
    		String jobName, 
    		byte jobType, 
    		byte approvalStatus,
    		Date registerDatetime, 
    		Date recruitmentStartDatetime, 
    		Date recruitmentEndDatetime, 
    		Date selectionAnnouncement, 
    		Date workStartDatetime, 
            Date workEndDatetime, 
            Byte clientAccountType, 
    		String mainImg, 
    		Boolean hasUnReadMessage,
    		Byte reportFlag,
    		Byte settlementOrderStatus,
    		int subscriberNumber,
    		Short applicantCount,
    		String workPrefectureId,
    		Byte clientPaymentType,
    		Byte openFlag,
    		Boolean subscriberUnjougeFlag,
    		Boolean subscriberUnsettlementFlag,
    		Boolean subscriberFailureFlag,
    		Boolean offerInofferFlag,
    		Boolean offerFailureFlag,
    		Boolean offerUnsettlementFlag,
    		Boolean offerPaiedFlag,
    		String main,
    		int offerType
    	){
    	this.id = id;
    	this.version = version;
    	this.clientId = clientId;
    	this.jobToken = BigIntObfuscator.obfuscateForJobId(id, jobType);
    	this.token = token;
    	this.jobName = jobName;
    	this.jobType = jobType;
    	this.approvalStatus = approvalStatus;
    	this.registerDatetime = registerDatetime;
    	this.recruitmentStartDatetime = recruitmentStartDatetime;
    	this.recruitmentEndDatetime = recruitmentEndDatetime;
    	this.selectionAnnouncement = selectionAnnouncement;
    	this.workStartDatetime = workStartDatetime;
        this.workEndDatetime = workEndDatetime;
        this.clientAccountType = clientAccountType;
    	this.mainImg = mainImg;
    	this.hasUnReadMessage = hasUnReadMessage;
    	this.reportFlag = reportFlag;
    	this.settlementOrderStatus = settlementOrderStatus;
    	this.subscriberNumber = subscriberNumber;
    	this.applicantCount = applicantCount;
    	this.workPrefectureId = workPrefectureId;
    	this.clientPaymentType = clientPaymentType;
    	this.openFlag = openFlag;
    	this.subscriberUnjougeFlag = subscriberUnjougeFlag;
    	this.subscriberUnsettlementFlag = subscriberUnsettlementFlag;
    	this.subscriberFailureFlag = subscriberFailureFlag;
    	this.offerInofferFlag = offerInofferFlag;
    	this.offerFailureFlag = offerFailureFlag;
    	this.offerUnsettlementFlag = offerUnsettlementFlag;
    	this.offerPaiedFlag = offerPaiedFlag;
    	this.jobStatusCode = setJobStatusCode(jobType, approvalStatus, recruitmentStartDatetime, recruitmentEndDatetime, selectionAnnouncement, workStartDatetime, workEndDatetime, subscriberUnjougeFlag, subscriberUnsettlementFlag, subscriberFailureFlag, offerInofferFlag, offerFailureFlag, offerUnsettlementFlag, offerPaiedFlag, reportFlag, subscriberNumber, settlementOrderStatus);
    	this.main = main;
    	this.offerType = offerType;
    }

	//HBLAB 20210527 Add job list dto
    public ClientJobListDto(
            long id,
            long version,
            long clientId,
            String jobToken,
            String token,
            String jobName,
            byte jobType,
            byte approvalStatus,
            Date registerDatetime,
            Date recruitmentStartDatetime,
            Date recruitmentEndDatetime,
            Date selectionAnnouncement,
            Date workStartDatetime,
            Date workEndDatetime,
            Byte clientAccountType,
            String mainImg,
            Boolean hasUnReadMessage,
            Byte reportFlag,
            Byte settlementOrderStatus,
            int subscriberNumber,
            Short applicantCount,
            String workPrefectureId,
            Byte clientPaymentType,
            Byte openFlag,
            Boolean subscriberUnjougeFlag,
            Boolean subscriberUnsettlementFlag,
            Boolean subscriberFailureFlag,
            Boolean offerInofferFlag,
            Boolean offerFailureFlag,
            Boolean offerUnsettlementFlag,
            Boolean offerPaiedFlag,
            String main,
            int offerType,
            int countCastRecommend
    ){
        this.id = id;
        this.version = version;
        this.clientId = clientId;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(id, jobType);
        this.token = token;
        this.jobName = jobName;
        this.jobType = jobType;
        this.approvalStatus = approvalStatus;
        this.registerDatetime = registerDatetime;
        this.recruitmentStartDatetime = recruitmentStartDatetime;
        this.recruitmentEndDatetime = recruitmentEndDatetime;
        this.selectionAnnouncement = selectionAnnouncement;
        this.workStartDatetime = workStartDatetime;
        this.workEndDatetime = workEndDatetime;
        this.clientAccountType = clientAccountType;
        this.mainImg = mainImg;
        this.hasUnReadMessage = hasUnReadMessage;
        this.reportFlag = reportFlag;
        this.settlementOrderStatus = settlementOrderStatus;
        this.subscriberNumber = subscriberNumber;
        this.applicantCount = applicantCount;
        this.workPrefectureId = workPrefectureId;
        this.clientPaymentType = clientPaymentType;
        this.openFlag = openFlag;
        this.subscriberUnjougeFlag = subscriberUnjougeFlag;
        this.subscriberUnsettlementFlag = subscriberUnsettlementFlag;
        this.subscriberFailureFlag = subscriberFailureFlag;
        this.offerInofferFlag = offerInofferFlag;
        this.offerFailureFlag = offerFailureFlag;
        this.offerUnsettlementFlag = offerUnsettlementFlag;
        this.offerPaiedFlag = offerPaiedFlag;
        this.jobStatusCode = setJobStatusCode(jobType, approvalStatus, recruitmentStartDatetime, recruitmentEndDatetime, selectionAnnouncement, workStartDatetime, workEndDatetime, subscriberUnjougeFlag, subscriberUnsettlementFlag, subscriberFailureFlag, offerInofferFlag, offerFailureFlag, offerUnsettlementFlag, offerPaiedFlag, reportFlag, subscriberNumber, settlementOrderStatus);
        this.main = main;
        this.offerType = offerType;
        this.countCastRecommend = countCastRecommend;
    }

    // クライアント案件一覧
    public ClientJobListDto(
            long id,
            String jobName,
            byte jobType,
            byte approvalStatus,
            Date recruitmentStartDatetime,
            Integer appearanceFee,
            int offerType,
            String jobDetails
    ){
        this.id = id;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(id, jobType);
        this.jobName = jobName;
        this.jobType = jobType;
        this.approvalStatus = approvalStatus;
        this.recruitmentStartDatetime = recruitmentStartDatetime;
        this.appearanceFee = appearanceFee;
        this.offerType = offerType;
        this.jobDetails = jobDetails;
    }


    public static Integer setJobStatusCode(byte jobType, byte approvalStatus, Date recruitmentStartDatetime, Date recruitmentEndDatetime, Date selectionAnnouncement, Date workStartDatetime, Date workEndDatetime, Boolean subscriberUnjougeFlag, Boolean subscriberUnsettlementFlag, Boolean subscriberFailureFlag, Boolean offerInofferFlag, Boolean offerFailureFlag, Boolean offerUnsettlementFlag, Boolean offerPaiedFlag, Byte reportFlag, int subscriberNumber, Byte settlementOrderStatus) {
        Integer jobStatusCode = null;
        Date now = new Date();
        
        switch (approvalStatus) {
            case 0 : // 承認ステータス = 0
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DRAFT;
                break;
            case 4 : // 承認ステータス = 4
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_WITHDRAWAL;
                break;
            case 3 : // 承認ステータス = 3
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DENIAL;
                break;
            case 1 : // 承認ステータス = 1
                jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_APPLYING;
                break;
            case 2 : // 承認ステータス = 2
                // 古い案件で、各日付がnullの場合は「完了」と判定
                if (recruitmentStartDatetime == null || recruitmentEndDatetime == null || workStartDatetime == null || workEndDatetime == null || (jobType == 0 && selectionAnnouncement == null)) {
                    jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DONE;
                    break;
                }
                // 稼働開始日以降で、完了報告フラグ == 1
                if (now.compareTo(workStartDatetime) == 1 && reportFlag == (byte)1) {
                    jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DONE;
                    break;
                // 募集オファーの場合
                } else if (jobType == (byte)0) {
                    // 選考結果発表の翌日の日時を取得
                    Date selectionAnnouncementNextDay = DateHelper.getNextDay(selectionAnnouncement);
                    // 選考結果発表翌日を過ぎて、キャストが全員不合格または応募者が０人
                    if (now.compareTo(selectionAnnouncementNextDay) == 1 && (subscriberFailureFlag || subscriberNumber == 0)) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_DONE;
                        break;
                    // 選考結果発表翌日または稼働開始時日時を過ぎて、合格キャストが未決済
                    } else if ((now.compareTo(selectionAnnouncementNextDay) == 1 || now.compareTo(workStartDatetime) == 1) && subscriberUnsettlementFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_OUTSTANDING;
                        break;
                    // 選考結果発表翌日または稼働開始時日時を過ぎて、未選考キャストあり
                    } else if ((now.compareTo(selectionAnnouncementNextDay) == 1 || now.compareTo(workStartDatetime) == 1) && subscriberUnjougeFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_NOT_DECISION;
                        break;
                    // 稼働開始日時を過ぎて、決済ステータス=1、かつ完了報告フラグ != 1
                    } else if (now.compareTo(workStartDatetime) == 1 && settlementOrderStatus != null && settlementOrderStatus == (byte)1 && reportFlag != (byte)1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_UNRATED;
                        break;
                    // 掲載終了日時を過ぎた
                    } else if (now.compareTo(recruitmentEndDatetime) == 1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_POST_EXIT;
                        break;
                    // 掲載開始日時以降で、掲載終了日時より前
                    } else if (now.compareTo(recruitmentStartDatetime) >= 0 && now.compareTo(recruitmentEndDatetime) == -1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_WANTED;
                        break;
                    // 掲載開始日時より前
                    } else if (now.compareTo(recruitmentStartDatetime) == -1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_APPROVED;
                        break;
                    } else {
                        break;
                    }
                // 指名オファーの場合
                } else {
                    // 全員が不成立の場合
                    if (offerFailureFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_FAILURE_CAST;
                        break;
                    // オファー回答期限を過ぎて、全員がオファー中（無反応）の場合
                    } else if (now.compareTo(recruitmentEndDatetime) == 1 && offerInofferFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_FAILURE_EXPIRED;
                        break;
                    // オファー回答期限または稼働開始日時を過ぎて、未決済のキャストあり
                    } else if ((now.compareTo(recruitmentEndDatetime) == 1 || now.compareTo(workStartDatetime) == 1) && offerUnsettlementFlag) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_OUTSTANDING;
                        break;
                    // 稼働開始日時を過ぎて、成立キャストがいて、完了報告フラグが != 1
                    } else if (now.compareTo(workStartDatetime) == 1 && offerPaiedFlag && reportFlag != (byte)1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_UNRATED;
                        break;
                    // 稼働開始日時までで、承諾済みのキャストあり
                    } else if (now.compareTo(workStartDatetime) == -1 && (offerUnsettlementFlag || offerPaiedFlag)) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_CONSENT;
                        break;
                    // オファー回答期限まで
                    } else if (now.compareTo(recruitmentEndDatetime) == -1) {
                        jobStatusCode = Constants.JobStatusCodes.DISP_STATUS_IN_OFFER;
                        break;
                    } else {
                        break;
                    }
                }
        }

        return jobStatusCode;
    }

}
