package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.Date;
import java.util.List;

/**
 * キャスト案件一覧 DTO
 */
@Data
@ToString
public class CastJobListDto {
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

	// HBLab - AnHV 2021/02/25
	private Byte auditionFlag;

	public CastJobListDto(
			String jobId,
			String jobName,
			byte jobType,
			byte approvalStatus,
			Date recruitmentEndDatetime,
			String mainImg,
			String workPrefectureId,
			Byte openFlag,
			String main,
			Integer offerType,
			byte auditionFlag
			) {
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
	}

}
