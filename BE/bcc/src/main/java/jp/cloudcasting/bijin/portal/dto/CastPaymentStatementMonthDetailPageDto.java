package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

@Data
@ToString
public class CastPaymentStatementMonthDetailPageDto {

    private String profileCode;
    private String fullName;
    private String zip;
    private String address;
    private Date paymentDate;
    private Long sumPaymentAmount;
    private Long sumWithholdingTaxAmount;
    private Long sumCCServiceUsageFee;
    private Long transferFee;
    //Number 10 is Payment amount-(withholding tax amount + CC service usage fee + transfer fee)
    private String bankName;
    private String branchName;
    private String depositItem;
    private String accountNumber;
    private String accountHolderNameKana;
    private String taxRegistrationNumber;
    private String transactionDate;
    private Long paymentConsumptionTax;
    private Long offsetConsumptionTax;
    private Byte version;

    public CastPaymentStatementMonthDetailPageDto() { }

    public CastPaymentStatementMonthDetailPageDto(
            String profileCode,
            String firstName,
            String lastName,
            String zip,
            Byte currentPrefecturesId,
            String address1,
            String address2,
            Date paymentDate,
            Long sumPaymentAmount,
            Long sumWithholdingTaxAmount,
            Long sumCCServiceUsageFee,
            Long transferFee,
            //Number 10 is Payment amount-(withholding tax amount + CC service usage fee + transfer fee)
            String bankName,
            String branchName,
            String depositItem,
            String accountNumber,
            String accountHolderNameKana,
            String taxRegistrationNumber,
            String transactionDate,
            Long paymentConsumptionTax,
            Long offsetConsumptionTax,
            Byte version

    ) {
        this.profileCode = profileCode;
        this.fullName = lastName + " " + firstName;
        this.zip = Crypto.decrypt(zip);
        this.address = getPrefectureById(currentPrefecturesId) + " " +
                (Objects.isNull(Crypto.decrypt(address1)) ? "" : Crypto.decrypt(address1))
                + " " +
                (Objects.isNull(Crypto.decrypt(address2)) ? "" : Crypto.decrypt(address2));
        this.paymentDate = paymentDate;
        this.sumPaymentAmount = sumPaymentAmount;
        this.sumWithholdingTaxAmount = sumWithholdingTaxAmount;
        this.sumCCServiceUsageFee = sumCCServiceUsageFee;
        this.transferFee = transferFee;
        this.bankName = bankName;
        this.branchName = branchName;
        this.depositItem = depositItem;
        this.accountNumber = accountNumber;
        this.accountHolderNameKana = accountHolderNameKana;
        this.taxRegistrationNumber = taxRegistrationNumber;
        this.transactionDate = transactionDate;
        this.paymentConsumptionTax = paymentConsumptionTax;
        this.offsetConsumptionTax = offsetConsumptionTax;
        this.version = version;
    }

    private String getPrefectureById(Byte prefectureId) {

        StringBuilder prefectureLabel = new StringBuilder();

        if (Objects.isNull(prefectureId)) {
            prefectureLabel.append("---");
        } else if (prefectureId == 0) {
                // 未設定とする
                prefectureLabel.append("---");
        } else if (prefectureId == 99) {
            prefectureLabel.append("海外");
        } else {
            Map<String, Byte> prefectures = Constants.Model.PREFECTURES;
            for (Map.Entry<String, Byte> entry : prefectures.entrySet()) {
                if (entry.getValue() == prefectureId) {
                    prefectureLabel.append(entry.getKey());
                    break;
                }
            }
        }

        return prefectureLabel.toString();
    }
}
