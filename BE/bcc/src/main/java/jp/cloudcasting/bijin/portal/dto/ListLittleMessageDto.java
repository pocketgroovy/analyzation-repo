package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.v2.model.dto.CastMessageCancelDto;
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
public class ListLittleMessageDto {
    private Long subscriberId;
    private Long offerId;
    private String profileCode;
    private Byte subscriberStatus;
    private String subscriberStatusText;
    private String subscriberNickname;
    private String imagePath;
    private boolean clientHasUnreadMessages;
    private Date latestUpdate;
    private Byte settlementStatus;
    private String lastMessage;
    private JobMessageDto job;
    private Long clientId;
    private Long modelId;
    private CastMessageCancelDto castMessageCancel;

    public ListLittleMessageDto() {
    }
}
