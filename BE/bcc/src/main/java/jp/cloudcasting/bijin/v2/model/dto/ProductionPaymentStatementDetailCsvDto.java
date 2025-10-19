package jp.cloudcasting.bijin.v2.model.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Data;

@Data
public class ProductionPaymentStatementDetailCsvDto {

    public static final String[] PAYMENT_CSV_REQUIRED_HEADERS = {
            "プロダクションコード",
            "プロフィールコード",
            "振込日",
            "決済ID",
            "支払金額",
            "源泉徴収税額",
            "CCサービス利用料"
    };

    @CsvBindByName(column = "プロダクションコード")
    private String productionCode;

    @CsvBindByName(column = "プロフィールコード")
    private String profileCode;

    @CsvBindByName(column = "振込日")
    private String paymentDate;

    @CsvBindByName(column = "決済ID")
    private String paymentId;

    @CsvBindByName(column = "支払金額")
    private String paymentAmount;

    @CsvBindByName(column = "源泉徴収税額")
    private String amountWithheldAtSource;

    @CsvBindByName(column = "CCサービス利用料")
    private String serviceFee;
}
