package jp.cloudcasting.bijin.common.enums.message;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.MessageConstants;

import java.util.Objects;

/**
 * Text and messages for subscriber status
 */
public enum SubscriberStatus {
    STATUS_APPLYING((byte) 0, "未判定", "応募中", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_DECLINED((byte) 1, "辞退", "辞退", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_PASS_UNPAID((byte) 2, "決済待ち", "決済待ち", MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_PASS, MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_PASS),
    STATUS_PASS_PAID((byte) 2, "起用確定", "起用確定", MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_PASS, MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_PASS),
    STATUS_REVIEW((byte) 3, "検討中", "検討中", MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_REVIEW, MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_REVIEW),
    STATUS_FAIL((byte) 4, "不採用", "不採用", MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_FAIL_SUBSCRIBER, MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_FAIL_SUBSCRIBER);

    private final byte statusNumber;
    private final String statusTextClient;
    private final String statusTextCast;
    private final String messageToClient;
    private final String messageToCast;

    SubscriberStatus(byte statusNumber, String statusTextClient, String statusTextCast, String messageToClient, String messageToCast) {
        this.statusNumber = statusNumber;
        this.statusTextClient = statusTextClient;
        this.statusTextCast = statusTextCast;
        this.messageToClient = messageToClient;
        this.messageToCast = messageToCast;
    }

    public String getStatusTextClient() {
        return statusTextClient;
    }

    public String getStatusTextCast() {
        return statusTextClient;
    }

    /**
     * Get status text from admin
     *
     * @param statusNumber subscriber status
     * @return value of status number
     */
    public static String getStatusTextMessageAdminClient(byte statusNumber, Byte settlementStatus) {
        for (SubscriberStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                if (statusNumber == (byte) 2) {
                    if (Objects.isNull(settlementStatus) || settlementStatus == 0) {
                        return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, STATUS_PASS_UNPAID.getStatusTextClient());
                    } else {
                        return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, STATUS_PASS_PAID.getStatusTextClient());
                    }
                }
                return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, status.statusTextClient);
            }
        }
        return "";
    }

    /**
     * Get status text from system
     *
     * @param statusNumber subscriber status
     * @return value of status number
     */
    public static String getStatusTextMessageAdminCast(byte statusNumber, Byte settlementStatus) {
        for (SubscriberStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                if (statusNumber == Constants.Subscriber.SubscriberStatus.PASS) {
                    if (Objects.isNull(settlementStatus) || settlementStatus == 0) {
                        return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, STATUS_PASS_UNPAID.getStatusTextCast());
                    } else {
                        return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, STATUS_PASS_PAID.getStatusTextCast());
                    }
                }
                return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, status.getStatusTextCast());
            }
        }
        return "";
    }

    /**
     * Get status text from system
     *
     * @param statusNumber subscriber status
     * @return value of status number
     */
    public static String getStatusTextMessageSystemClient(byte statusNumber, Byte settlementStatus) {
        for (SubscriberStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                if (statusNumber == Constants.Subscriber.SubscriberStatus.PASS) {
                    if (Objects.isNull(settlementStatus) || settlementStatus == 0) {
                        return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, STATUS_PASS_UNPAID.getStatusTextClient());
                    } else {
                        return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, STATUS_PASS_PAID.getStatusTextClient());
                    }
                }
                return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, status.statusTextClient);
            }
        }
        return "";
    }

    /**
     * Get status text
     *
     * @param statusNumber subscriber status
     * @return value of status number
     */
    public static String getStatusTextMessageSystemCast(byte statusNumber, Byte settlementStatus) {
        for (SubscriberStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                if (statusNumber == (byte) 2) {
                    if (Objects.isNull(settlementStatus) || settlementStatus == 0) {
                        return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, STATUS_PASS_UNPAID.getStatusTextCast());
                    } else {
                        return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, STATUS_PASS_PAID.getStatusTextCast());
                    }
                }
                return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, status.statusTextCast);
            }
        }
        return "";
    }

    /**
     * Get message from system to cast
     *
     * @param statusNumber subscriber status
     * @return message from system to cast
     */
    public static String getMessageFromSystemToCast(byte statusNumber) {
        for (SubscriberStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return String.format(status.messageToCast, status.statusTextCast);
            }
        }
        return "";
    }

    /**
     * Get message from system to client
     *
     * @param statusNumber subscriber status
     * @return message from system to client
     */
    public static String getSystemMessageToClientByStatus(byte statusNumber) {
        for (SubscriberStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return status.messageToClient.replaceFirst("%s", status.statusTextClient);
            }
        }
        return "";
    }

}
