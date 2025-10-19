package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.SubscriberForMultipleMessage;
import jp.cloudcasting.bijin.common.entity.OfferForMultipleMessage;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 応募者（一括メッセージ送信用） DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubscriberForMultipleMessageDto {

	private Long id;
	private String nickname;
	private String imagePath;
	private byte subscriberStatus;
	private byte settlementStatus;


	public SubscriberForMultipleMessageDto(SubscriberForMultipleMessage subscriber) {
		this(
			subscriber.getId(),
			subscriber.getNickname(),
			subscriber.getImagePath(),
			subscriber.getSubscriberStatus(),
			subscriber.getSettlementStatus()
		);
	}

	public SubscriberForMultipleMessageDto(OfferForMultipleMessage offer) {
		this(
			offer.getId(),
			offer.getUserByReceiverId().getName(),
			offer.getModelByReceiverId().getBmsImageHash1(),
			offer.getStatus() == null ? -1 : offer.getStatus(),
			offer.getStatus() != null ? (offer.getStatus() == 10 ? (byte)1 : (byte)0) : (byte)0
		);
	}

	

}

