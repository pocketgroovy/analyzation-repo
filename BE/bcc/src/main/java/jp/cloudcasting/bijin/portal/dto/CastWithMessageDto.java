package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.Iterator;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;
import lombok.ToString;
import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;

/**
 * メッセージ情報付きキャスト
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CastWithMessageDto {

	private Long userId;
	private String profileCode;
	private Long senderUserId;
	private String image;
	private String name;
	private int notReadNum;
	private String latestMessage;
	private Timestamp latestSentAt;

}