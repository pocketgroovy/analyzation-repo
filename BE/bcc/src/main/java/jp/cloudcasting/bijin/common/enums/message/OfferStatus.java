package jp.cloudcasting.bijin.common.enums.message;

import jp.cloudcasting.bijin.portal.MessageConstants;

/**
 * Text and messages for offer status
 */
public enum OfferStatus {
    STATUS_APPLYING((byte) 0, "申請中", "申請中", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_WITHDRAWN((byte) 1, "取り下げ", "取り下げ", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_FAIL((byte) 2, "不成立", "不成立", MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_FAIL_OFFER, MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_FAIL_OFFER),
    STATUS_REJECT((byte) 3, "辞退", "辞退", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_NOT_ACCEPTED((byte) 4, "不成立", "不成立", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_DENIED((byte) 5, "否認", "否認", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_WAITING_RESPONSE((byte) 6, "回答待ち", "回答待ち", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM),
    STATUS_REVIEW((byte) 7, "キャスト検討中", "キャスト検討中", MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_REVIEW, MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_REVIEW),
    STATUS_PASS((byte) 8, "キャスト承諾", "承諾（選考待ち）", MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_PASS, MessageConstants.UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_PASS),
    STATUS_ACCEPTED_SUCCESS((byte) 10, "成立（合格）", "成立（合格）", MessageConstants.UPDATE_STATUS_FROM_SYSTEM, MessageConstants.UPDATE_STATUS_FROM_SYSTEM);

    private final byte statusNumber;
    private final String statusTextClient;
    private final String statusTextCast;
    private final String messageToClient;
    private final String messageToCast;

    OfferStatus(byte statusNumber, String statusTextClient, String statusTextCast, String messageToClient, String messageToCast) {
        this.statusNumber = statusNumber;
        this.statusTextClient = statusTextClient;
        this.statusTextCast = statusTextCast;
        this.messageToClient = messageToClient;
        this.messageToCast = messageToCast;
    }

    /**
     * Get status text
     *
     * @param statusNumber offer status
     * @return value of status number
     */
    public static String getStatusTextMessageAdminClient(byte statusNumber) {
        for (OfferStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, status.statusTextClient);
            }
        }
        return "";
    }

    /**
     * Get status text
     *
     * @param statusNumber offer status
     * @return value of status number
     */
    public static String getStatusTextMessageAdminCast(byte statusNumber) {
        for (OfferStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return String.format(MessageConstants.UPDATE_STATUS_MESSAGE_FROM_ADMIN, status.statusTextCast);
            }
        }
        return "";
    }

    /**
     * Get status text
     *
     * @param statusNumber offer status
     * @return value of status number
     */
    public static String getStatusTextMessageSystemClient(byte statusNumber) {
        for (OfferStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, status.statusTextClient);
            }
        }
        return "";
    }

    /**
     * Get status text
     *
     * @param statusNumber offer status
     * @return value of status number
     */
    public static String getStatusTextMessageSystemCast(byte statusNumber) {
        for (OfferStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return String.format(MessageConstants.UPDATE_STATUS_FROM_SYSTEM, status.statusTextCast);
            }
        }
        return "";
    }

    /**
     * Get message from system to client
     *
     * @param statusNumber offer status
     * @return message from system to client
     */
    public static String getSystemMessageToClientByOfferStatus(byte statusNumber) {
        for (OfferStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return status.messageToClient.replaceFirst("%s", status.statusTextClient);
            }
        }
        return "";
    }

    /**
     * Get message from system to cast
     *
     * @param statusNumber offer status
     * @return message from system to cast
     */
    public static String getSystemMessageToCastByOfferStatus(byte statusNumber) {
        for (OfferStatus status : values()) {
            if (status.statusNumber == statusNumber) {
                return String.format(status.messageToCast, status.statusTextCast);
            }
        }
        return "";
    }

    public byte getStatusNumber() {
        return statusNumber;
    }

}
