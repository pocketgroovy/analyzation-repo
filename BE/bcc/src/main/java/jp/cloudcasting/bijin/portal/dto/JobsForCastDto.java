package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.JobForCast;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.CastFeeCalculator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.Date;

/**
 * 案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobsForCastDto {

	private long jobId;
	private String jobToken;
	private String jobName;
	private byte jobType;
	private String mainImg;
	private String workPrefectureId;
    private int offerType;
	private String recommendImg;
	private Date recruitmentEndDatetime;

	// hblab add 25/02/2021
	private byte auditionFlag;
	private byte auditionExternalLinkFlag;
	//end hblab add 25/02/2021
	private String jobCatchCopy;
	private int appearanceFee;
	private boolean hasTaxCode;
	private boolean isStartCCI;


	public JobsForCastDto(JobForCast job) {
		this(
		        job.getId(),
				BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
		        job.getJobName(),
				job.getJobType(),
				job.getMainImg(),
				job.getWorkPrefectureId(),
				job.getOfferType(),
				job.getRecommendImg(),
				job.getRecruitmentEndDatetime(),
				// hblab add 25/02/2021
				job.getAuditionFlag(),
				job.getAuditionExternalLinkFlag(),
				//end hblab add 25/02/2021
				job.getJobCatchCopy(),
				0,
				false,
				false
		);
	}

	public JobsForCastDto(JobForCast job, boolean hasTaxCode, boolean isStartCCI, int castFeeRatio, boolean inProduction) {
		this(
				job.getId(),
				BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
				job.getJobName(),
				job.getJobType(),
				job.getMainImg(),
				job.getWorkPrefectureId(),
				job.getOfferType(),
				job.getRecommendImg(),
				job.getRecruitmentEndDatetime(),
				// hblab add 25/02/2021
				job.getAuditionFlag(),
				job.getAuditionExternalLinkFlag(),
				//end hblab add 25/02/2021
				job.getJobCatchCopy(),
				CastFeeCalculator.calcFeeCCI(job.getAppearanceFee(), castFeeRatio, inProduction, hasTaxCode, isStartCCI),
				hasTaxCode,
				isStartCCI
		);
	}

	public JobsForCastDto(Job job, boolean hasTaxCode, boolean isStartCCI, int castFeeRatio, boolean inProduction) {
		this(
				job.getId(),
				BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
				job.getJobName(),
				job.getJobType(),
				job.getMainImg(),
				job.getWorkPrefectureId(),
				job.getOfferType(),
				job.getRecommendImg(),
				job.getRecruitmentEndDatetime(),
				// hblab add 25/02/2021
				(byte) 0,
				(byte) 0,
				//end hblab add 25/02/2021
				job.getCatchCopy(),
				CastFeeCalculator.calcFeeCCI(job.getAppearanceFee(), castFeeRatio, inProduction, hasTaxCode, isStartCCI),
				hasTaxCode,
				isStartCCI
		);
	}
}
