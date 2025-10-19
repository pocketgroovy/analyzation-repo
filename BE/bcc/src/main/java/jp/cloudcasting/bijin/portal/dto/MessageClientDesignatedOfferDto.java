package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * メッセージ DTO
 */
@Data
@AllArgsConstructor
@ToString
public class MessageClientDesignatedOfferDto {
	private String lineAccessToken;
	private String email;
	private String name;
	private Byte typeId;
	private Long userId;

	public MessageClientDesignatedOfferDto() {
	}
}