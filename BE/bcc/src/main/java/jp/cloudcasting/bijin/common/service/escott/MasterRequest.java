package jp.cloudcasting.bijin.common.service.escott;

import lombok.Data;

/**
 * s-SCOTT オンライン取引 電文項目 共通部
 */
@Data
class MasterRequest {

    /** 1.マーチャント ID */
    private String merchantId;

    /** 2.マーチャントパスワード */
    private String merchantPass;

    /** 3.処理通番 */
    private String transactionId;

    /** 4.取引日付 */
    private String transactionDate;

    /** 5.処理区分 */
    private String operateId;

    /** 6.貴社自由領域１ */
    private String merchantFree1;

    /** 7.貴社自由領域２ */
    private String merchantFree2;

    /** 8.貴社自由領域３ */
    private String merchantFree3;

//    /** 9.プロセスID */
//    private String processId;
//
//    /** 10.プロセスパスワード */
//    private String processPass;
//
//    /** 11.処理結果コード */
//    private String responseCd;
//
//    /** 12.店舗コード */
//    private String tenantId;
//
//    /** 13.会員 ID */
//    private String kaiinId;
//
//    /** 14.会員パスワード */
//    private String kaiinPass;

    /** 15.カード番号 */
    private String cardNo;

    /** 16.カード有効期限 YYMM */
    private String cardExp;

    /** 17.支払区分 */
    private String payType;

    /** 18.利用金額 */
    private String amount;

    /** 19.セキュリティコード */
    private String secCd;
    
    /** トークン(トークン決済用) */
    private String token;

//    /** 20.カナ氏名（姓）*/
//    private String kanaSei;
//
//    /** 21.カナ氏名（名）*/
//    private String kanaMei;
//
//    /** 22.生月日 MMDD */
//    private String birthDay;
//
//    /** 23.電話番号 */
//    private String telNo;
//
//    /** 24.eLIO 認証 */
//    private String eLIO;
//
//    /** 25.3D メッセージバージョン */
//    private String messageVersionNo3D;
//
//    /** 26.3D トランザクション ID */
//    private String transactionId3D;
//
//    /** 27.エンコード済 XID */
//    private String encodeXId3D;
//
//    /** 28.ステータス */
//    private String transactionStatus3D;
//
//    /** 29.CAVV アルゴリズム */
//    private String CAVVAlgorithm3D;
//
//    /** 30.CAVV */
//    private String CAVV3D;
//
//    /** 31.ECI */
//    private String ECI3D;
//
//    /** 32.カード番号（3D）*/
//    private String PANCardNo3D;
//
//    /** 33.カード会社コード */
//    private String companyCd;
//
//    /** 34.承認番号 */
//    private String approveNo;
//
//    /** 35.認証結果1 */
//    private String mcSecCd;
//
//    /** 35.認証結果2 */
//    private String mcKanaSei;
//
//    /** 35.認証結果3 */
//    private String mcKanaMei;
//
//    /** 35.認証結果4 */
//    private String mcBirthDay;
//
//    /** 35.認証結果5 */
//    private String mcTelNo;
}