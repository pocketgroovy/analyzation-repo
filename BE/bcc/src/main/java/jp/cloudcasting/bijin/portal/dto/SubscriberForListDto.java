package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jp.cloudcasting.bijin.common.entity.SubscriberForList;

/**
 * 応募者（軽量化） DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubscriberForListDto {

	private Long id;
	private String profileCode;
	private String nickname;
	private String lastName;
	private String firstName;
	private String evaluation;
	private Long jobId;
	private String jobToken;
	private String jobName;
	private byte jobType;
	private boolean clientHasUnreadMessages;
	private byte settlementStatus;
	private byte subscriberStatus;
	private String subscriberStatusText;
	private Date registerDatetime;

	public SubscriberForListDto(SubscriberForList subscriber) {
		this(
				subscriber.getId(),
				subscriber.getProfileCode(),
				subscriber.getNickname(),
				subscriber.getLastName(),
				subscriber.getFirstName(),
				subscriber.getEvaluation(),
				subscriber.getJobId(),
				subscriber.getJobToken(),
				subscriber.getJobName(),
				subscriber.getJobType(),
				subscriber.isClientHasUnreadMessages(),
				subscriber.getSettlementStatus(),
				subscriber.getSubscriberStatus(),
				subscriber.getSubscriberStatusText(),
				subscriber.getRegisterDatetime()
		);
	}

}

