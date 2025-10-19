package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.OfferSimple;
import jp.cloudcasting.bijin.common.entity.SubscriberSimple;
import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.enums.CancelStatus;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.print.attribute.standard.DateTimeAtCompleted;

/**
 * お仕事履歴 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ModelJobHistoryDto {

    private long jobId;
    private String jobToken;
    private String offerToken;   
    private String offerJobToken; 
    private String jobName;
    private byte jobType;
    private String mainImg;
    private Byte increaseFlag;
    private byte subscriberStatus;
    private byte status;
    private byte approvalStatus;
    private Byte reporterType;
    private Long offerId;
    private Long subscriberId;
    private Date sortDate;
    private Long settlementOrderId;
    private Date recruitmentEndDatetime;
    private Byte adminApprovalFlag;
    private Byte castAcknowledgmentFlag;
    private Date workEndDateTime;
    private Byte reportedFlag;
    private byte settlementStatus;
    private Date workStartDateTime;
    private CancelStatus cancelStatus;
    private CancelType cancelType;
    private Long clientId;
}
