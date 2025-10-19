package jp.cloudcasting.bijin.portal.form.enterprise;

import lombok.Data;
import lombok.ToString;

/**
 * Created 2020.07.29
 */
@Data
@ToString
public class EditEnterpriseNotificationSettingForm {

    private Long userId;
    private Byte castAppointmentNotificationFlg;
    private Byte messageToCastNotificationFlg;
    private Byte offerToCastNotificationFlg;
    private Byte offerApprovalNotificationFlg;
    private Byte messageToEnterpriseNotificationFlg;
    private Byte lineOnlyNotificationFlg;
    private Long version;

}
