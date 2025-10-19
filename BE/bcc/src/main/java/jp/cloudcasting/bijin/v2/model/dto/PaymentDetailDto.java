package jp.cloudcasting.bijin.v2.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.enums.BankAccountNameType;
import jp.cloudcasting.bijin.v2.util.CryptoTool;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

@Data
@NoArgsConstructor
public class PaymentDetailDto {

    private Long jobId;
    private String jobName;
    private String jobToken;
    private Byte jobType;
    private Long subscriberId;
    private Long offerId;
    private String clientName;
    private String clientUrl;
    private Float castFeeRatio;
    private Date approvalDate;
    private Float serviceCastFee;
    private Date operationEndDatetime;
    private Date paymentDueDate;
    private String accountHolderName;
    private String accountHolderNameKana;
    private BankAccountNameType accountNameType;
    private Integer appearanceFee;
    private boolean hasTaxCode;
    private Float remuneration = 0F;
    private Float serviceFee = 0F;
    private Float balance = 0F;
    private String modelName;
    private String profileCode;
    private boolean inProduction;
    private Long remunerationId;
    private Integer addFee;
    private Boolean increaseFlag;
    private String increaseCondition;
    private Long updateOrderId;
    private Boolean isStartCCInvoice;
    private List<IncreaseRemunerationDto> increaseRemunerations = new ArrayList<>();

    @JsonIgnore
    private Date registerDateTime;
    private Byte increaseType;

    private Date transactionDatetime;

    public PaymentDetailDto(
        Long jobId,
        String jobName,
        String jobToken,
        Byte jobType,
        Date approvalDate,
        Float serviceCastFee,
        Integer appearanceFee,
        String clientName,
        Date registerDateTime,
        String clientUrl,
        Integer castFeeRatio,
        Long subscriberId,
        Long offerId,
        Date operationEndDatetime,
        String accountHolderName,
        String accountHolderNameKana,
        Byte accountNameType,
        String taxCode,
        String encryptionKey,
        String modelName,
        String profileCode,
        Long organizerId,
        Long remunerationId,
        Integer addFee,
        Boolean increaseFlag,
        String increaseCondition,
        Long updateOrderId
    ) {
        CryptoTool crypto = !StringUtils.isBlank(encryptionKey) ? CryptoTool.of(encryptionKey) : null;
        this.jobId = jobId;
        this.jobName = jobName;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(jobId, jobType);
        this.jobType = jobType;
        this.subscriberId = subscriberId;
        this.offerId = offerId;
        this.clientName = clientName;
        this.clientUrl = clientUrl;
        this.castFeeRatio = ObjectUtils.isNotEmpty(organizerId) ? castFeeRatio.floatValue() / 100F : 1;
        this.approvalDate = approvalDate;
        this.serviceCastFee = serviceCastFee;
        this.operationEndDatetime = operationEndDatetime;
        this.accountHolderName = ObjectUtils.isNotEmpty(crypto) ? crypto.decrypt(accountHolderName) : "";
        this.accountHolderNameKana = ObjectUtils.isNotEmpty(crypto) ? crypto.decrypt(accountHolderNameKana) : "";
        this.accountNameType = BankAccountNameType.getEnum(accountNameType);
        this.hasTaxCode = ObjectUtils.isNotEmpty(taxCode);
        this.appearanceFee = appearanceFee;
        this.modelName = modelName;
        this.profileCode = profileCode;
        this.inProduction = ObjectUtils.isNotEmpty(organizerId);
        this.remunerationId = remunerationId;
        this.addFee = addFee;
        this.increaseFlag = increaseFlag;
        this.increaseCondition = increaseCondition;
        this.updateOrderId = updateOrderId;
        this.paymentDueDate = handlePaymentDueDate(DateTimeUtils.toLocalDate(this.operationEndDatetime));
        this.isStartCCInvoice = null;
        this.registerDateTime = registerDateTime;
    }

    public PaymentDetailDto(
            Long jobId,
            String jobName,
            String jobToken,
            Byte jobType,
            Date approvalDate,
            Float serviceCastFee,
            Integer appearanceFee,
            String clientName,
            Date registerDateTime,
            String clientUrl,
            Integer castFeeRatio,
            Long subscriberId,
            Long offerId,
            Date operationEndDatetime,
            String accountHolderName,
            String accountHolderNameKana,
            Byte accountNameType,
            String taxCode,
            String encryptionKey,
            String modelName,
            String profileCode,
            Long organizerId,
            Byte increaseType,
            Long remunerationId,
            Integer addFee,
            Boolean increaseFlag,
            String increaseCondition,
            Long updateOrderId
    ) {
        CryptoTool crypto = !StringUtils.isBlank(encryptionKey) ? CryptoTool.of(encryptionKey) : null;
        this.jobId = jobId;
        this.jobName = jobName;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(jobId, jobType);
        this.jobType = jobType;
        this.subscriberId = subscriberId;
        this.offerId = offerId;
        this.clientName = clientName;
        this.clientUrl = clientUrl;
        this.castFeeRatio = ObjectUtils.isNotEmpty(organizerId) ? castFeeRatio.floatValue() / 100F : 1;
        this.approvalDate = approvalDate;
        this.serviceCastFee = serviceCastFee;
        this.operationEndDatetime = operationEndDatetime;
        this.accountHolderName = ObjectUtils.isNotEmpty(crypto) ? crypto.decrypt(accountHolderName) : "";
        this.accountHolderNameKana = ObjectUtils.isNotEmpty(crypto) ? crypto.decrypt(accountHolderNameKana) : "";
        this.accountNameType = BankAccountNameType.getEnum(accountNameType);
        this.hasTaxCode = ObjectUtils.isNotEmpty(taxCode);
        this.appearanceFee = appearanceFee;
        this.modelName = modelName;
        this.profileCode = profileCode;
        this.inProduction = ObjectUtils.isNotEmpty(organizerId);
        this.remunerationId = remunerationId;
        this.addFee = addFee;
        this.increaseFlag = increaseFlag;
        this.increaseCondition = increaseCondition;
        this.updateOrderId = updateOrderId;
        this.paymentDueDate = handlePaymentDueDate(DateTimeUtils.toLocalDate(this.operationEndDatetime));
        this.isStartCCInvoice = null;
        this.registerDateTime = registerDateTime;
        this.increaseType = (increaseType);
    }

    private Date handlePaymentDueDate(LocalDate dateTime) {
        LocalDate lastDayOfMonth = DateTimeUtils.lastDayOfMonth(dateTime);
        return Date.from(lastDayOfMonth.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
    }
}
