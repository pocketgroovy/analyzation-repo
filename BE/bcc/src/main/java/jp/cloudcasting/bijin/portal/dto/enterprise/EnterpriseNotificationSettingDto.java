package jp.cloudcasting.bijin.portal.dto.enterprise;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;
import org.apache.commons.lang3.StringUtils;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseNotificationSetting;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * Created 2020.07.29
 */
@Data
@AllArgsConstructor
@ToString
public class EnterpriseNotificationSettingDto {

    private Long userId;
    private Byte castAppointmentNotificationFlg;
    private Byte messageToCastNotificationFlg;
    private Byte offerToCastNotificationFlg;
    private Byte offerApprovalNotificationFlg;
    private Byte messageToEnterpriseNotificationFlg;
    private Byte lineOnlyNotificationFlg;
    private Long version;
    private Boolean isAgency;
    private byte agencyAuthorityLevel;

    public EnterpriseNotificationSettingDto(EnterpriseNotificationSetting notification, boolean isAgency, Long userId, Byte agencyAuthorityLevel) {
        if(isAgency){
            this.userId = notification == null ? userId : notification.getUserId();
            this.castAppointmentNotificationFlg = (byte)0;
            this.messageToCastNotificationFlg = (byte)0;
            this.offerToCastNotificationFlg = (byte)0;
            this.offerApprovalNotificationFlg = notification == null ? (byte)1 : notification.getOfferApprovalNotificationFlg();
            if(agencyAuthorityLevel == (byte)2){
                // 代理店　権限レベル強の場合はメッセージ通知フラグ使用可能
                this.messageToEnterpriseNotificationFlg = notification == null ? (byte)1 : notification.getMessageToEnterpriseNotificationFlg();
            }else{
                // 代理店　権限レベル弱の場合はメッセージ通知フラグ使用不能
                this.messageToEnterpriseNotificationFlg = (byte)0;
            }
            this.lineOnlyNotificationFlg = notification == null ? (byte)0 : notification.getLineOnlyNotificationFlg();
            this.version = notification == null ? (long)0 : notification.getVersion();
        }else{
            this.userId = notification == null ? userId : notification.getUserId();
            this.castAppointmentNotificationFlg = notification == null ? (byte)1 : notification.getCastAppointmentNotificationFlg();
            this.messageToCastNotificationFlg = notification == null ? (byte)1 : notification.getMessageToCastNotificationFlg();
            this.offerToCastNotificationFlg = notification == null ? (byte)1 : notification.getOfferToCastNotificationFlg();
            this.offerApprovalNotificationFlg = notification == null ? (byte)1 : notification.getOfferApprovalNotificationFlg();
            this.messageToEnterpriseNotificationFlg = notification == null ? (byte)1 : notification.getMessageToEnterpriseNotificationFlg();
            this.lineOnlyNotificationFlg = notification == null ? (byte)0 : notification.getLineOnlyNotificationFlg();
            this.version = notification == null ? (long)0 : notification.getVersion();
        }
        this.isAgency = isAgency;
        this.agencyAuthorityLevel = agencyAuthorityLevel;
    }

    public boolean getFlagByType(byte type){
        boolean result = false;
        switch(type){
            case (byte)1:
                result = this.castAppointmentNotificationFlg == 1 ? true : false;
                break;
            case (byte)2:
                result = this.messageToCastNotificationFlg == 1 ? true : false;
                break;
            case (byte)3:
                result = this.offerToCastNotificationFlg == 1 ? true : false;
                break;
            case (byte)4:
                result = this.offerApprovalNotificationFlg == 1 ? true : false;
                break;
            case (byte)5:
                result = this.messageToEnterpriseNotificationFlg == 1 ? true : false;
                break;
        }
        return result;
    }

}
