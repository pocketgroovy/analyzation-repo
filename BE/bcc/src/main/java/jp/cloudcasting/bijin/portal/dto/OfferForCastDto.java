package jp.cloudcasting.bijin.portal.dto;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.CastFeeCalculator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import org.thymeleaf.util.ListUtils;

import jp.cloudcasting.bijin.common.entity.OfferForCast;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

/**
 * メッセージ DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferForCastDto {

	public static final byte USERTYPE_ADMIN = 0;
    public static final byte USERTYPE_CLIENT = 1;
	public static final byte USERTYPE_MODEL = 2;
	public static final byte USERTYPE_TALENT = 4;

	private long id;
	private String jobName;
	private byte jobType;
	private String mainImg;
	private Integer offerType;
	private String workPrefectureId;
	private Date recruitmentEndDatetime;
	private String offerToken;
	private String jobToken;
	private Byte status;
	private String jobCatchCopy;
	private int appearanceFee;
	private boolean hasTaxCode;
	private boolean isStartCCI;

	public OfferForCastDto(OfferForCast offer, boolean hasTaxCode, boolean isStartCCI, int castFeeRatio, boolean inProduction) {
		this(
				offer.getId(),
				offer.getJobName(),
				offer.getJobType(),
				offer.getMainImg(),
				offer.getOfferType(),
				offer.getWorkPrefectureId(),
				offer.getRecruitmentEndDatetime(),
				BigIntObfuscator.obfuscate(offer.getId()),
				BigIntObfuscator.obfuscateForJobId(offer.getJobId(), offer.getJobType()),
				offer.getStatus(),
				offer.getJobCatchCopy(),
				CastFeeCalculator.calcFeeCCI(offer.getAppearanceFee(), castFeeRatio, inProduction, hasTaxCode, isStartCCI),
				hasTaxCode,
				isStartCCI
		);
	}

}
