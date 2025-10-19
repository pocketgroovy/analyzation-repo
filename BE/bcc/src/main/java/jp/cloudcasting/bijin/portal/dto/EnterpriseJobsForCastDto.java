package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.EnterpriseJobForCast;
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
public class EnterpriseJobsForCastDto {

	private long jobId;
	private String jobToken;
	private String jobName;
	private byte jobType;
	private String mainImg;
	private String workPrefectureId;
    private int offerType;
	private String recommendImg;
	private Date workStartDatetime;
	private String jobCatchCopy;
	private int appearanceFee;
	private boolean hasTaxCode;
	private boolean isStartCCI;


	public EnterpriseJobsForCastDto(EnterpriseJobForCast job) {
		this(
		        job.getId(),
				BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
		        job.getJobName(),
				job.getJobType(),
				job.getMainImg(),
				job.getWorkPrefectureId(),
				job.getOfferType(),
				job.getRecommendImg(),
				job.getWorkStartDatetime(),
				job.getJobCatchCopy(),
				0,
				false,
				false
		);
	}

	public EnterpriseJobsForCastDto(EnterpriseJobForCast job, boolean hasTaxCode, boolean isStartCCI, int castFeeRatio, boolean inProduction) {
		this(
				job.getId(),
				BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
				job.getJobName(),
				job.getJobType(),
				job.getMainImg(),
				job.getWorkPrefectureId(),
				job.getOfferType(),
				job.getRecommendImg(),
				job.getWorkStartDatetime(),
				job.getJobCatchCopy(),
				CastFeeCalculator.calcFeeCCI(job.getAppearanceFee(), castFeeRatio, inProduction, hasTaxCode, isStartCCI),
				hasTaxCode,
				isStartCCI
		);
	}
}
