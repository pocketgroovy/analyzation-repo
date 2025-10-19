package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.util.CastFeeCalculator;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * キャスト案件一覧 DTO
 */
@Data
@ToString
public class CastJobListNewDto {
	private String jobId;
	private String jobName;
	private byte jobType;
	private byte approvalStatus;
	private Date recruitmentEndDatetime;
	private String mainImg;
	private String workPrefectureId;
	private Byte openFlag;
	private String main;
	private Integer offerType;
	private Byte auditionFlag;
	private String jobCatchCopy;
	private int appearanceFee;
	private boolean hasTaxCode;
	private boolean isStartCCI;

	public CastJobListNewDto(String jobId,
							 String jobName,
							 byte jobType,
							 byte approvalStatus,
							 Date recruitmentEndDatetime,
							 String mainImg,
							 String workPrefectureId,
							 Byte openFlag,
							 String main,
							 Integer offerType,
							 byte auditionFlag,
							 String jobCatchCopy,
							 int appearanceFee,
							 boolean hasTaxCode,
							 boolean isStartCCI,
							 int castFeeRatio,
							 boolean inProduction) {
		this.jobId = jobId;
		this.jobName = jobName;
		this.jobType = jobType;
		this.approvalStatus = approvalStatus;
		this.recruitmentEndDatetime = recruitmentEndDatetime;
		this.mainImg = mainImg;
		this.workPrefectureId = workPrefectureId;
		this.openFlag = openFlag;
		this.main = main;
		this.offerType = offerType;
		this.auditionFlag = auditionFlag;
		this.jobCatchCopy = jobCatchCopy;
		this.appearanceFee = CastFeeCalculator.calcFeeCCI(appearanceFee, castFeeRatio, inProduction, hasTaxCode, isStartCCI);
		this.hasTaxCode = hasTaxCode;
		this.isStartCCI = isStartCCI;
	}

}
