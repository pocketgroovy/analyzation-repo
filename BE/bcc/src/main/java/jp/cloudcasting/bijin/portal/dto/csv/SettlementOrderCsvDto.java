package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.portal.dto.OfferDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class SettlementOrderCsvDto {
    //決済ID
    private Long id;
    //企業名
    private ClientDto client;
    //決済案件ID
    private JobDto job;
    //決済オファーID
    private OfferDto offer;
    //決済金額
    private Integer invoiceAmount;
    //ギャラ
    private Integer remuneration;
    //消費税
    private Integer consumptionTaxCost;
    //ソニペ手数料
    private Integer sonyPaymentCost;
    //マッチング手数料
    private Integer matchingCommissionCost;
    //決済人数
    private Integer count;
    //登録日時
    private Date registerDatetime;
    //ステータス
    private byte status;
    //備考
    private String statusText;
    //クレジット会社
    private String creditCompanyName;
    //アカウントタイプ
    private byte accountType;
    //支払いタイプ
    private byte paymentType;
    //取引日時
    private Date transactionDatetime;
    //決済方法
    private String settlementType;
    
    
    private String jobToken;
    private Long jobId;
    private Byte jobType;
    private String agencyCode;
    private Long clientId;
    private String allianceIndificationCode;
    private String allianceName;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
    private String clinetName;
    private Byte typeId;
    private String clientNameKana;
    private String clientTel;
    private String clientZip;
    private String clientUrl;
    private Byte prefectureId;
    private String address1;
    private String address2;
    private String staffDivision;
    private String staffPosition;
    private String staffName;
    private String staffNameKana;
    private String email;
    private Date created;
    private String url;
    private String jobName;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Date oldestRedisterClientReportDate;
    private Date oldestRedisterCastReportDate;
    
    private int addFeeTotal;
    private int overMatchingCommissionCost;
    
    //消費税率
    private String consumptionTax;
    
    private String remarks;
    private String profileCode;
    private String castStatus;
    private int row;

    private Float serviceCastFee;

    /**
     * 計算
     * @param settlementOrder
     */
    //小計
    private Integer subtotal;

    private byte reportFlag;
    
    //手数料無料人数
    private Long matchingCommissionFreeCount;

    private byte addSettlementFlag;

    private String allianceSubdomain;
    private Integer statusCancel;
    private String remarkCancel;
    private Byte typeCancel;
    private LocalDateTime updatedAtCancel;
    private Byte increaseType;

    public SettlementOrderCsvDto(Long id, String jobToken, Long jobId, Byte jobType, Date transactionDatetime, String agencyCode, Long clientId, Byte usageCorporateAbbreviation, String corporateAbbreviation, String clinetName, String clientNameKana,  String clientTel, String clientZip, Byte prefectureId, String address1, String address2, String staffDivision, String staffPosition, String staffName, String staffNameKana, String email, Date created, String url, String jobName, String settlementType, String creditCompanyName, Integer count, Integer remuneration, Integer matchingCommissionCost, Long matchingCommissionFreeCount, Integer consumptionTaxCost, int invoiceAmount, Date workStartDatetime, Date workEndDatetime, Date oldestRedisterClientReportDate, Date oldestRedisterCastReportDate, int addFeeTotal, int overMatchingCommissionCost, String consumptionTax, String remarks, byte addSettlementFlag, byte increaseType) {
        this.id = id;
        this.jobToken = jobToken;
        this.jobId = jobId;
        this.jobType = jobType;
        this.transactionDatetime = transactionDatetime;
        this.agencyCode = agencyCode;
        this.clientId = clientId;
        this.usageCorporateAbbreviation = usageCorporateAbbreviation;
        this.corporateAbbreviation = corporateAbbreviation;
        this.clinetName = clinetName;
        this.clientNameKana = clientNameKana;
        this.clientTel = clientTel;
        this.clientZip = clientZip;
        this.prefectureId = prefectureId;
        this.address1 = address1;
        this.address2 = address2;
        this.staffDivision = staffDivision;
        this.staffPosition = staffPosition;
        this.staffName = staffName;
        this.staffNameKana = staffNameKana;
        this.email = email;
        this.created = created;
        this.url = url;
        this.jobName = jobName;
        this.settlementType = settlementType;
        this.creditCompanyName = creditCompanyName;
        this.count = count;
        this.remuneration = remuneration;
        this.matchingCommissionCost = matchingCommissionCost;
        this.matchingCommissionFreeCount = matchingCommissionFreeCount;
        this.consumptionTaxCost = consumptionTaxCost;
        this.invoiceAmount = invoiceAmount;
        this.workStartDatetime = workStartDatetime;
        this.workEndDatetime = workEndDatetime;
        this.oldestRedisterClientReportDate = oldestRedisterClientReportDate;
        this.oldestRedisterCastReportDate = oldestRedisterCastReportDate;
        this.addFeeTotal = addFeeTotal;
        this.overMatchingCommissionCost = overMatchingCommissionCost;
        this.consumptionTax = consumptionTax;
        this.remarks = remarks;
        this.addSettlementFlag = addSettlementFlag;
        this.increaseType = increaseType;
    }


    public SettlementOrderCsvDto(Long id, String jobToken, Long jobId, Byte jobType, Date transactionDatetime, String agencyCode, Long clientId, Byte usageCorporateAbbreviation, String corporateAbbreviation, String clinetName, String clientTel, String clientZip, Byte prefectureId, String address1, String address2, String staffDivision, String staffPosition, String staffName, String staffNameKana, String email, String jobName, String settlementType, String creditCompanyName, Integer count, Integer remuneration, Integer matchingCommissionCost, Long matchingCommissionFreeCount, Integer consumptionTaxCost, int invoiceAmount, Date workStartDatetime, Date workEndDatetime, Date oldestRedisterClientReportDate, Date oldestRedisterCastReportDate, int addFeeTotal, int overMatchingCommissionCost, String consumptionTax, String remarks, String profileCode, String castStatus, byte increaseType) {
    	this.id = id;
    	this.jobToken = jobToken; 
    	this.jobId = jobId; 
    	this.jobType = jobType;
    	this.transactionDatetime = transactionDatetime; 
    	this.agencyCode = agencyCode; 
    	this.clientId = clientId; 
    	this.usageCorporateAbbreviation = usageCorporateAbbreviation; 
    	this.corporateAbbreviation = corporateAbbreviation; 
    	this.clinetName = clinetName; 
    	this.clientTel = clientTel; 
    	this.clientZip = clientZip; 
    	this.prefectureId = prefectureId; 
    	this.address1 = address1; 
    	this.address2 = address2; 
    	this.staffDivision = staffDivision; 
    	this.staffPosition = staffPosition; 
    	this.staffName = staffName; 
    	this.staffNameKana = staffNameKana; 
    	this.email = email; 
    	this.jobName = jobName; 
    	this.settlementType = settlementType; 
    	this.creditCompanyName = creditCompanyName; 
    	this.count = count; 
    	this.remuneration = remuneration; 
    	this.matchingCommissionCost = matchingCommissionCost; 
    	this.matchingCommissionFreeCount = matchingCommissionFreeCount; 
    	this.consumptionTaxCost = consumptionTaxCost; 
    	this.invoiceAmount = invoiceAmount; 
    	this.workStartDatetime = workStartDatetime; 
    	this.workEndDatetime = workEndDatetime; 
    	this.oldestRedisterClientReportDate = oldestRedisterClientReportDate; 
    	this.oldestRedisterCastReportDate = oldestRedisterCastReportDate; 
    	this.addFeeTotal = addFeeTotal;
    	this.overMatchingCommissionCost = overMatchingCommissionCost;
    	this.consumptionTax = consumptionTax;
    	this.remarks = remarks;
    	this.profileCode = profileCode;
    	this.castStatus = castStatus;
        this.increaseType = increaseType;
    }

    public SettlementOrderCsvDto(Long id,
                                Long jobId, 
                                Byte jobType, 
                                int row, 
                                Date transactionDatetime, 
                                Long clientId,
                                String allianceIndificationCode,
                                String allianceName,
                                Byte usageCorporateAbbreviation, 
                                String corporateAbbreviation, 
                                String clinetName, 
                                String clientNameKana, 
                                String clientTel, 
                                String clientZip,
                                String address1, 
                                String address2, 
                                String staffDivision, 
                                String staffPosition, 
                                String staffName, 
                                String staffNameKana, 
                                String email,
                                String jobName, 
                                Integer count, 
                                Integer remuneration, 
                                Integer matchingCommissionCost, 
                                Long matchingCommissionFreeCount, 
                                Integer consumptionTaxCost,
                                int overMatchingCommissionCost, 
                                String consumptionTax, 
                                String remarks, 
                                byte addSettlementFlag,
                                String settlementType,
                                String allianceSubdomain,
                                Byte paymentType,
                                Byte prefectureId,
                                Integer invoiceAmount,
                                Byte increaseType
                                 ) {
        this.id = id;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(jobId.longValue(), jobType.byteValue());
        this.jobId = jobId;
        this.jobType = jobType;
        this.row = row;
        this.transactionDatetime = transactionDatetime;
        this.clientId = clientId;
        this.allianceIndificationCode = allianceIndificationCode;
        this.allianceName = allianceName;
        this.usageCorporateAbbreviation = usageCorporateAbbreviation;
        this.corporateAbbreviation = corporateAbbreviation;
        this.clinetName = clinetName;
        this.clientNameKana = clientNameKana;
        this.clientTel = clientTel;
        this.clientZip = clientZip;
        this.address1 = address1;
        this.address2 = address2;
        this.staffDivision = staffDivision;
        this.staffPosition = staffPosition;
        this.staffName = staffName;
        this.staffNameKana = staffNameKana;
        this.email = email;
        this.jobName = jobName;
        this.count = count;
        this.remuneration = remuneration;
        this.matchingCommissionCost = matchingCommissionCost;
        this.matchingCommissionFreeCount = matchingCommissionFreeCount;
        this.consumptionTaxCost = consumptionTaxCost;
        this.overMatchingCommissionCost = overMatchingCommissionCost;
        this.consumptionTax = consumptionTax;
        this.remarks = remarks;
        this.addSettlementFlag = addSettlementFlag;
        this.settlementType = settlementType;
        this.allianceSubdomain = allianceSubdomain;
        this.paymentType = paymentType;
        this.prefectureId = prefectureId;
        this.invoiceAmount = invoiceAmount;
        this.increaseType = increaseType;
    }


    public SettlementOrderCsvDto(Long id, 
                                String jobToken, 
                                Long jobId, 
                                Byte jobType, 
                                Date transactionDatetime, 
                                String agencyCode, 
                                Long clientId, 
                                String allianceIndificationCode,
                                String allianceName,
                                Byte usageCorporateAbbreviation, 
                                String corporateAbbreviation, 
                                String clinetName,
                                String clientKana,
                                Byte typeId, 
                                String clientTel, 
                                String clientZip, 
                                Byte prefectureId, 
                                String address1, 
                                String address2, 
                                String staffDivision, 
                                String staffPosition, 
                                String staffName, 
                                String staffNameKana, 
                                String email, 
                                String jobName, 
                                String settlementType, 
                                String creditCompanyName, 
                                Integer count, 
                                Integer remuneration, 
                                Integer matchingCommissionCost, 
                                Long matchingCommissionFreeCount, 
                                Integer consumptionTaxCost, 
                                int invoiceAmount, 
                                Date workStartDatetime, 
                                Date workEndDatetime, 
                                Date oldestRedisterClientReportDate, 
                                Date oldestRedisterCastReportDate, 
                                int addFeeTotal, 
                                int overMatchingCommissionCost, 
                                String consumptionTax, 
                                String remarks, 
                                String profileCode, 
                                String castStatus,
                                byte addSettlementFlag,
                                String clientUrl,
                                Date created,
                                String allianceSubdomain,
                                Integer statusCancel,
                                String remarkCancel,
                                Byte typeCancel,
                                LocalDateTime updatedAtCancel,
                                byte increaseType) {
    	this.id = id;
    	this.jobToken = jobToken; 
    	this.jobId = jobId; 
    	this.jobType = jobType;
    	this.transactionDatetime = transactionDatetime; 
    	this.agencyCode = agencyCode; 
        this.clientId = clientId; 
        this.allianceIndificationCode = allianceIndificationCode;
        this.allianceName = allianceName;
    	this.usageCorporateAbbreviation = usageCorporateAbbreviation; 
    	this.corporateAbbreviation = corporateAbbreviation; 
        this.clinetName = clinetName;
        this.clientNameKana = clientKana; 
    	this.typeId = typeId; 
    	this.clientTel = clientTel; 
    	this.clientZip = clientZip; 
    	this.prefectureId = prefectureId; 
    	this.address1 = address1; 
    	this.address2 = address2; 
    	this.staffDivision = staffDivision; 
    	this.staffPosition = staffPosition; 
    	this.staffName = staffName; 
    	this.staffNameKana = staffNameKana; 
    	this.email = email; 
    	this.jobName = jobName; 
    	this.settlementType = settlementType; 
    	this.creditCompanyName = creditCompanyName; 
    	this.count = count; 
    	this.remuneration = remuneration; 
    	this.matchingCommissionCost = matchingCommissionCost; 
    	this.matchingCommissionFreeCount = matchingCommissionFreeCount; 
    	this.consumptionTaxCost = consumptionTaxCost; 
    	this.invoiceAmount = invoiceAmount; 
    	this.workStartDatetime = workStartDatetime; 
    	this.workEndDatetime = workEndDatetime; 
    	this.oldestRedisterClientReportDate = oldestRedisterClientReportDate; 
    	this.oldestRedisterCastReportDate = oldestRedisterCastReportDate; 
    	this.addFeeTotal = addFeeTotal;
    	this.overMatchingCommissionCost = overMatchingCommissionCost;
    	this.consumptionTax = consumptionTax;
    	this.remarks = remarks;
    	this.profileCode = profileCode;
        this.castStatus = castStatus;
        this.addSettlementFlag = addSettlementFlag;
        this.clientUrl = clientUrl;
        this.created = created;
        this.allianceSubdomain = allianceSubdomain;
        this.statusCancel = statusCancel;
        this.remarkCancel = remarkCancel;
        this.typeCancel = typeCancel;
        this.updatedAtCancel = updatedAtCancel;
        this.increaseType = increaseType;
    }

    public SettlementOrderCsvDto(Long id,
                                 String jobToken,
                                 Long jobId,
                                 Byte jobType,
                                 Date transactionDatetime,
                                 String agencyCode,
                                 Long clientId,
                                 String allianceIndificationCode,
                                 String allianceName,
                                 Byte usageCorporateAbbreviation,
                                 String corporateAbbreviation,
                                 String clinetName,
                                 String clientKana,
                                 Byte typeId,
                                 String clientTel,
                                 String clientZip,
                                 Byte prefectureId,
                                 String address1,
                                 String address2,
                                 String staffDivision,
                                 String staffPosition,
                                 String staffName,
                                 String staffNameKana,
                                 String email,
                                 String jobName,
                                 String settlementType,
                                 String creditCompanyName,
                                 Integer count,
                                 Integer remuneration,
                                 Integer matchingCommissionCost,
                                 Long matchingCommissionFreeCount,
                                 Integer consumptionTaxCost,
                                 int invoiceAmount,
                                 Date workStartDatetime,
                                 Date workEndDatetime,
                                 Date oldestRedisterClientReportDate,
                                 Date oldestRedisterCastReportDate,
                                 int addFeeTotal,
                                 int overMatchingCommissionCost,
                                 String consumptionTax,
                                 String remarks,
                                 String profileCode,
                                 String castStatus,
                                 byte addSettlementFlag,
                                 String clientUrl,
                                 Date created,
                                 String allianceSubdomain,
                                 Integer statusCancel,
                                 String remarkCancel,
                                 Byte typeCancel,
                                 LocalDateTime updatedAtCancel,
                                 byte increaseType,
                                 Float serviceCastFee) {
        this.id = id;
        this.jobToken = jobToken;
        this.jobId = jobId;
        this.jobType = jobType;
        this.transactionDatetime = transactionDatetime;
        this.agencyCode = agencyCode;
        this.clientId = clientId;
        this.allianceIndificationCode = allianceIndificationCode;
        this.allianceName = allianceName;
        this.usageCorporateAbbreviation = usageCorporateAbbreviation;
        this.corporateAbbreviation = corporateAbbreviation;
        this.clinetName = clinetName;
        this.clientNameKana = clientKana;
        this.typeId = typeId;
        this.clientTel = clientTel;
        this.clientZip = clientZip;
        this.prefectureId = prefectureId;
        this.address1 = address1;
        this.address2 = address2;
        this.staffDivision = staffDivision;
        this.staffPosition = staffPosition;
        this.staffName = staffName;
        this.staffNameKana = staffNameKana;
        this.email = email;
        this.jobName = jobName;
        this.settlementType = settlementType;
        this.creditCompanyName = creditCompanyName;
        this.count = count;
        this.remuneration = remuneration;
        this.matchingCommissionCost = matchingCommissionCost;
        this.matchingCommissionFreeCount = matchingCommissionFreeCount;
        this.consumptionTaxCost = consumptionTaxCost;
        this.invoiceAmount = invoiceAmount;
        this.workStartDatetime = workStartDatetime;
        this.workEndDatetime = workEndDatetime;
        this.oldestRedisterClientReportDate = oldestRedisterClientReportDate;
        this.oldestRedisterCastReportDate = oldestRedisterCastReportDate;
        this.addFeeTotal = addFeeTotal;
        this.overMatchingCommissionCost = overMatchingCommissionCost;
        this.consumptionTax = consumptionTax;
        this.remarks = remarks;
        this.profileCode = profileCode;
        this.castStatus = castStatus;
        this.addSettlementFlag = addSettlementFlag;
        this.clientUrl = clientUrl;
        this.created = created;
        this.allianceSubdomain = allianceSubdomain;
        this.statusCancel = statusCancel;
        this.remarkCancel = remarkCancel;
        this.typeCancel = typeCancel;
        this.updatedAtCancel = updatedAtCancel;
        this.increaseType = increaseType;
        this.serviceCastFee = serviceCastFee;
    }

    //決済方法算出
    private static String getSettlementType(byte accountType, byte paymentType){

        if(accountType == 0 && paymentType == 0){
            return "請求なし";
        }else if(accountType == 1 && paymentType == 1){
            return "カード決済";
        }else{
            return "その他決済";
        }
    }

    private static ClientDto getUserCompany(SettlementOrder settlementOrder){
        if(settlementOrder.getJob() != null){
            if(settlementOrder.getJob().getClient() != null){
                return new ClientDto(settlementOrder.getJob().getClient());
            }

        }else{
            if(settlementOrder.getOffer().getUserBySubmitterId() != null){
                return new ClientDto(settlementOrder.getOffer().getUserBySubmitterId().getClients().iterator().next());
            }
        }
        return null;
    }
}
