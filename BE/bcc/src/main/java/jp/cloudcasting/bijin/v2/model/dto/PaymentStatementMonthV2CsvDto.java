package jp.cloudcasting.bijin.v2.model.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class PaymentStatementMonthV2CsvDto {

    public static final String[] PAYMENT_MONTH_V2_CSV_REQUIRED_HEADERS = {
            "プロフィールコード",
            "課税事業者登録番号",
            "取引日",
            "振込日",
            "合計_支払金額",
            "合計_源泉徴収税額",
            "合計_CCサービス利用料",
            "振込手数料",
            "うち消費税額_支払",
            "うち消費税額_相殺",
            "振込先銀行",
            "振込先支店",
            "預金種目",
            "口座番号",
            "口座名義（カナ）"
    };

    @CsvBindByName(column = "プロフィールコード")
    private String profileCode;

    @CsvBindByName(column = "課税事業者登録番号") // new
    private String taxRegistrationNumber;

    @CsvBindByName(column = "取引日") // new
    private String transactionDate;

    @CsvBindByName(column = "振込日")
    private String paymentDate;

    @CsvBindByName(column = "合計_支払金額")
    private String sumPaymentAmount;

    @CsvBindByName(column = "合計_源泉徴収税額")
    private String sumWithholdingTaxAmount;

    @CsvBindByName(column = "合計_CCサービス利用料")
    private String sumCCServiceUsageFee;

    @CsvBindByName(column = "振込手数料")
    private String transferFee;

    @CsvBindByName(column = "うち消費税額_支払") // new
    private String paymentConsumptionTax;

    @CsvBindByName(column = "うち消費税額_相殺") // new
    private String offsetConsumptionTax;

    @CsvBindByName(column = "振込先銀行")
    private String bankName;

    @CsvBindByName(column = "振込先支店")
    private String branchName;

    @CsvBindByName(column = "預金種目")
    private String depositItem;

    @CsvBindByName(column = "口座番号")
    private String accountNumber;

    @CsvBindByName(column = "口座名義（カナ）")
    private String accountHolderNameKana;
}
