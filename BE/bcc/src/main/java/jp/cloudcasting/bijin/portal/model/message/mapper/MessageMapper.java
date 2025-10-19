package jp.cloudcasting.bijin.portal.model.message.mapper;

import jp.cloudcasting.bijin.common.entity.MessageLight;
import jp.cloudcasting.bijin.portal.Constants;
import org.springframework.stereotype.Component;

import java.util.Date;

import static jp.cloudcasting.bijin.portal.Constants.Common.AccountType.*;

@Component
public class MessageMapper {

    private static final byte SEND_CAST = 0;
    private static final byte SEND_CLIENT = 1;
    private static final byte SEND_CLIENT_FROM_ADMIN = 2;

    public MessageLight createMessageWhenCastRegisteredDraft(String message,
                                                             byte sendType,
                                                             Long offerId,
                                                             Long subscriberId) {
        if (sendType == SEND_CAST) {
            return MessageLight.builder()
                    .subscriberId(subscriberId)
                    .senderId(ADMIN_ACCOUNT_ID)
                    .offerId(offerId)
                    .senderType((byte) 0)
                    .senderDatetime(new Date())
                    .receiverId(0)
                    .receiverType(SUBSCRIBER_ACCOUNT_ID)
                    .message(message)
                    .readFlg(Constants.Message.ReadFlg.NOT_READ)
                    .displayFlag((byte) 2)
                    .build();
        }

        if (sendType == SEND_CLIENT) {
            return MessageLight.builder()
                    .subscriberId(subscriberId)
                    .offerId(offerId)
                    .senderId(0)
                    .senderType((byte) 0)
                    .senderDatetime(new Date())
                    .receiverId(0)
                    .receiverType(CLIENT_ACCOUNT_ID)
                    .message(message)
                    .readFlg(Constants.Message.ReadFlg.NOT_READ)
                    .displayFlag((byte) 1)
                    .build();
        }

        if (sendType == SEND_CLIENT_FROM_ADMIN) {
            return MessageLight.builder()
                    .subscriberId(subscriberId)
                    .offerId(offerId)
                    .senderId(0)
                    .senderType((byte) 0)
                    .senderDatetime(new Date())
                    .receiverId(0)
                    .receiverType(CLIENT_ACCOUNT_ID)
                    .message(message)
                    .readFlg(Constants.Message.ReadFlg.READ)
                    .displayFlag((byte) 1)
                    .build();
        }

        return null;
    }
}
