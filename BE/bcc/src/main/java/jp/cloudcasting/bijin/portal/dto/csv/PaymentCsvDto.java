package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import org.apache.commons.lang3.StringUtils;


@Data
@AllArgsConstructor
@ToString
public class PaymentCsvDto {
    //決済ID
    private Long orderId;
    //増額ID情報
    private List<String> increaseRemunerationIDList;
    //決済日時
    private Date transactionDatetime;
    //クライアントID
    private Long clientId;
    //クライアント名
    private String clientName;
    //ユーザータイプ
    private byte typeId;
    //識別コード
    private String allianceIndificationCode;
    //アライアンス名
    private String allianceName;
    //エージェントコード
    private String agencyCode;
    //エージェント名
    private String agencyName;
    //案件名
    private String jobName;
    //案件ID(暗号)
    private String encryptJobId;
    //案件ID
    private Long jobId;
    //案件タイプ
    private byte jobType;
    //稼働終了日
    private Date workEndDatetime;
    //client評価報告日
    private Date clientRegisterDate;
    //cast評価報告日
    private Date castRegisterDate;
    //報酬
    private Integer remuneration;
    //増額報酬情報
    private List<Long> increaseRemunerationFeeList;
    //支払い合計
    private Long totalFee;
    //プロフィールコード
    private String profileCode;
    //プロダクションID
    private Long productionId;
    //プロダクション名
    private String productionName;
    //ニックネーム
    private String nickName;
    //姓名
    private String lastName;
    private String firstName;
    //振込先登録
    private String payee;
    //振込先登録日
    private Date registerDate;
    //ニックネームフリガナ
    private String nickNameKana;
    //姓名フリガナ
    private String lastNameKana;
    private String firstNameKana;
    //CC登録日
    private Date createdDate;
    //郵便番号
    private String zip;
    //住所
    private String address1;
    private String address2;
    //銀行名
    private String bankName;
    //支店名
    private String branchName;
    //口座番号
    private String accountNumber;
    //口座名義
    private String accountHolderName;
    //口座名義カナ
    private String accountHolderNameKana;
    //最終ログイン
    private Date lastLongin;
    //備考
    private String remarks;


    public PaymentCsvDto(Long orderId, List<IncreaseRemuneration> increaseRemunerationList, Date transactionDatetime,
                        Long clientId, String clientName, byte typeId, String allianceIndificationCode, String allianceName, String agencyCode, String agencyName,
                        String jobName, String encryptJobId, Long jobId, byte jobType, Date workEndDatetime,
                        Date clientRegisterDate, Date castRegisterDate,
                        int remuneration, String profileCode, Long productionId, String productionName,
                        String nickName, String lastName, String firstName, Date registerDate,
                        String nickNameKana, String lastNameKana, String firstNameKana, Date createdDate,
                        String zip, String address1,String address2,
                        String bankName,String branchName,String accountNumber,String accountHolderName,String accountHolderNameKana,
                        Date lastLongin, String remarks) {

        this.orderId = orderId;
        this.increaseRemunerationIDList = getIncreaseRemunerationIDList(increaseRemunerationList);
        this.transactionDatetime = transactionDatetime;
        this.clientId = clientId;
        this.clientName = clientName;
        this.typeId = typeId;
        this.allianceIndificationCode = allianceIndificationCode;
        this.allianceName = allianceName;
        this.agencyCode = agencyCode;
        this.agencyName = agencyName;
        this.jobName = jobName;
        this.encryptJobId = encryptJobId;
        this.jobId = jobId;
        this.jobType = jobType;
        this.workEndDatetime = workEndDatetime;
        this.clientRegisterDate = clientRegisterDate;
        this.castRegisterDate = castRegisterDate;
        this.remuneration = remuneration;
        this.increaseRemunerationFeeList = getIncreaseRemunerationFeeList(increaseRemunerationList);
        this.totalFee = getTotalFee(increaseRemunerationList, remuneration);
        this.profileCode = profileCode;
        this.productionId = productionId;
        this.productionName = productionName;
        this.nickName = nickName;
        this.lastName = lastName;
        this.firstName = firstName;
        this.payee = givePayee(bankName, branchName, accountNumber);
        this.registerDate = registerDate;
        this.nickNameKana = nickNameKana;
        this.lastNameKana = lastNameKana;
        this.firstNameKana = firstNameKana;
        this.createdDate = createdDate;
        this.zip = zip;
        this.address1 = address1;
        this.address2 = address2;
        this.bankName = bankName;
        this.branchName = branchName;
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.accountHolderNameKana = accountHolderNameKana;
        this.lastLongin = lastLongin;
        this.remarks = remarks;
    }


    //増額決済ID
    private static List<String> getIncreaseRemunerationIDList(List<IncreaseRemuneration> increaseRemunerationList) {
        List<String> resultList = new ArrayList<String>();
        for (IncreaseRemuneration entity : increaseRemunerationList) {
            resultList.add(entity.getUpdateOrderId()!=null ? Long.toString(entity.getUpdateOrderId()):"");
        }
        return resultList;
    }

    //増額報酬
    private static List<Long> getIncreaseRemunerationFeeList(List<IncreaseRemuneration> increaseRemunerationList) {
        List<Long> resultList = new ArrayList<Long>();
        for (IncreaseRemuneration entity : increaseRemunerationList) {
            resultList.add(Long.valueOf(entity.getAddFee()));
        }
        return resultList;
    }

    //支払い合計
    private static Long getTotalFee(List<IncreaseRemuneration> increaseRemunerationList, int remuneration) {
        int addTotal = remuneration;
        for (IncreaseRemuneration entity : increaseRemunerationList) {
            int addFee = entity.getAddFee();
            addTotal += addFee;
        }
        return Long.valueOf(addTotal);
    }

    //振込先登録判定
    private static String givePayee(String bankName, String branchName, String accountHolderName) {
        if (!StringUtils.isEmpty(bankName) && !StringUtils.isEmpty(branchName) && !StringUtils.isEmpty(accountHolderName)) {
            return "あり";
        } else {
            return "なし";
        }
    }

}
