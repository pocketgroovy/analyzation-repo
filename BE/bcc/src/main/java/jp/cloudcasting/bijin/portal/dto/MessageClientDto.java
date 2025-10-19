package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * メッセージ DTO
 */
@Data
@AllArgsConstructor
@ToString
public class MessageClientDto {
	private String lineAccessToken;
	private String email;
	private String nickname;

	public MessageClientDto() {
	}
}