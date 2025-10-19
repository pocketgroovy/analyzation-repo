package jp.cloudcasting.bijin.portal.dto.enterprise;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

/**
 * メッセージ DTO
 */
@Data
@ToString
public class EnterpriseMessageListDto {

	private long jobId;
	private String jobName;
	private byte jobType;
	private long subscriberId;
	private long offerId;
	private long userId;
	private String castName;
	private String bmsImageHash1;
	private String clientName;
	private Timestamp senderDatetime;
	private int unreadCount;
	private String lastMessage;
	private byte resultStatus;
	private long subscriberVersion;
	private String subscriberStatusText;
	private long appearanceFee;
	private String jobToken;
	private Integer cancelType;

	public EnterpriseMessageListDto(long jobId, String jobName, byte jobType, long subscriberId, long offerId, long userId, String castName, String bmsImageHash1, String clientName, Timestamp senderDatetime, int unreadCount, String lastMessage, byte resultStatus, Integer cancelType) {
		this.jobId = jobId;
		this.jobName = jobName;
		this.jobType = jobType;
		this.subscriberId = subscriberId;
		this.offerId = offerId;
		this.userId = userId;
		this.castName = castName;
		this.bmsImageHash1 = bmsImageHash1;
		this.clientName = clientName;
		this.senderDatetime = senderDatetime;
		this.unreadCount = unreadCount;
		this.lastMessage = lastMessage;
		this.resultStatus = resultStatus;
		this.jobToken = BigIntObfuscator.obfuscateForJobId(jobId, jobType);
		this.cancelType = cancelType;
	}
}
