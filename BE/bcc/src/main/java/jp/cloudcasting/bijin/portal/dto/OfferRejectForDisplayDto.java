package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.OfferReject;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import jp.cloudcasting.bijin.portal.Constants;

import java.util.Date;
import java.sql.Timestamp;

/**
 * 指名案件 拒否情報 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferRejectForDisplayDto {

    private long offerId;
    private byte rejectType;
    private String rejectTypeDisplayText;
    private String freeText;
    private byte reOfferRejectFlg;
    private Date preferredDate1;
    private String preferredTimeTypeText1;
    private Date preferredDate2;
    private String preferredTimeTypeText2;
    private byte scheduleUndecidedFlg;
    private int lowestAmount;
    private Date contractExpirationDate;
    private byte clientNotificationFlg;
    private String ContractContentDisplayText;
    private Timestamp created;
    

    public OfferRejectForDisplayDto(OfferReject offerReject){
        this(
                offerReject.getOfferId(),
                offerReject.getRejectType(),
                getRejectTypeText(offerReject.getRejectType()),
                offerReject.getFreeText(),
                offerReject.getReOfferRejectFlg(),
                offerReject.getScheduleUndecidedFlg() == (byte)1 ? null : offerReject.getPreferredDate1(),
                offerReject.getScheduleUndecidedFlg() == (byte)1 ? null : getPreferredTimeText(offerReject.getPreferredTimeType1()),
                offerReject.getScheduleUndecidedFlg() == (byte)1 ? null : offerReject.getPreferredDate2(),
                offerReject.getScheduleUndecidedFlg() == (byte)1 ? null : getPreferredTimeText(offerReject.getPreferredTimeType2()),
                offerReject.getScheduleUndecidedFlg(),
                offerReject.getLowestAmount(),
                offerReject.getContractExpirationDate(),
                offerReject.getClientNotificationFlg(),
                createContractContentDisplayText(
                    offerReject.getContractPeriodFlg(),
                    offerReject.getContractContentFlg(),
                    offerReject.getWorkAreaFlg(),
                    offerReject.getOtherFlg()
                ),
                offerReject.getCreated()
            );
    }
    
    private static String createContractContentDisplayText(
        byte contractPeriodFlg,
        byte contractContentFlg,
        byte workAreaFlg,
        byte otherFlg
    ){
        String result = "";
        if(contractPeriodFlg == (byte)1) result += "契約期間　";
        if(contractContentFlg == (byte)1) result += "活動内容　";
        if(workAreaFlg == (byte)1) result += "活動エリア　";
        if(otherFlg == (byte)1) result += "その他";
        return result;
    }

    private static String getPreferredTimeText(byte preferredTimeType){
        String result = "";
        if(preferredTimeType > (byte)0){
            result = Constants.OfferReject.PREFERRED_TIME_TYPES.get(preferredTimeType);
        }
        return result;
    }

    private static String getRejectTypeText(byte rejectType){
        String result = "";
        if(rejectType > (byte)0){
            result = Constants.OfferReject.REJECT_TYPES.get(rejectType);
        }
        return result;
    }
    
}
