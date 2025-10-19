package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.OfferReject;
import jp.cloudcasting.bijin.portal.dto.OfferRejectDto;
import lombok.*;

import java.util.Date;

/**
 * 指名案件　拒否情報追加フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AddOfferRejectForm extends RecordForm<OfferReject, OfferRejectDto> {
    public AddOfferRejectForm() {
        super(OfferReject.class, OfferRejectDto.class);
    }

    private long offerId;
    private byte rejectType;
    private String freeText;
    private byte reOfferRejectFlg;
    private Date preferredDate1;
    private byte preferredTimeType1;
    private Date preferredDate2;
    private byte preferredTimeType2;
    private byte scheduleUndecidedFlg;
    private int lowestAmount;
    private byte contractPeriodFlg;
    private byte contractContentFlg;
    private byte workAreaFlg;
    private byte otherFlg;
    private Date contractExpirationDate;
    private byte clientNotificationFlg;

}
