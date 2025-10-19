package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.OfferReject;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import java.util.Date;

/**
 * 指名案件 拒否情報 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferRejectDto {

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

    public OfferRejectDto(OfferReject offerReject){
        this(
                offerReject.getOfferId(),
                offerReject.getRejectType(),
                offerReject.getFreeText(),
                offerReject.getReOfferRejectFlg(),
                offerReject.getPreferredDate1(),
                offerReject.getPreferredTimeType1(),
                offerReject.getPreferredDate2(),
                offerReject.getPreferredTimeType2(),
                offerReject.getScheduleUndecidedFlg(),
                offerReject.getLowestAmount(),
                offerReject.getContractPeriodFlg(),
                offerReject.getContractContentFlg(),
                offerReject.getWorkAreaFlg(),
                offerReject.getOtherFlg(),
                offerReject.getContractExpirationDate(),
                offerReject.getClientNotificationFlg()
            );
    }
}
