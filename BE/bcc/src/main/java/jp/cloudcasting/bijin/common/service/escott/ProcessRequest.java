package jp.cloudcasting.bijin.common.service.escott;

import lombok.Data;

/**
 * s-SCOTT オンライン取引 電文項目 共通部
 */
@Data
class ProcessRequest {

    /** 1.マーチャント ID */
    private String merchantId;

    /** 2.マーチャントパスワード */
    private String merchantPass;

    /** 3.処理通番 */
    private String transactionId;

    /** 4.取引日付 yyyyMMdd */
    private String transactionDate;

    /** 5.処理区分 */
    private String operateId;

    /** 6.貴社自由領域１ */
    private String merchantFree1;

    /** 7.貴社自由領域２ */
    private String merchantFree2;

    /** 8.貴社自由領域３ */
    private String merchantFree3;

    /** 9.プロセスID */
    private String processId;

    /** 10.プロセスパスワード */
    private String processPass;

//    /** 11.処理結果コード */
//    private String ResponseCd;
//
//    /** 12.会員ID */
//    private String KaiinId;
//
//    /** 13.会員パスワード */
//    private String KaiinPass;
//
    /** 14.利用金額 */
    private String amount;

    /** 15.売上計上日 yyyyMMdd */
    private String salesDate;

//    /** 16.カード会社コード */
//    private String companyCd;
//
//    /** 17.承認番号 */
//    private String approveNo;
}