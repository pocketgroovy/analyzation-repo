package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.ClientCsv;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;

/**
 * クライアント DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientCsvDto {
    private Long id;
    private String allianceIndificationCode;
    private String allianceName;
    private String allianceSubDomain;
    private String staffName;
    private String staffNameKana;
    private String url;
    private String tel;
    private String emergencyContact;
    private String zip;
    private Byte prefectureId;
    private String address1;
    private String address2;
    private String name;
    private String kana;
    private String email;
    private Timestamp lastLogin;
    private Timestamp created;
    private String agencyCode;
    private Integer recruitmentCount;
    private Integer designationCount;
    private Integer recruitmentEstablishmentCount;
    private Integer designationEstablishmentCount;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
    private String profileCode;
    private Byte newsletterReceiptFlg;
    private Byte clientPaymentType;
    private Integer industryGroup;
    private Integer industryType;
    private Integer materialInIndustry;

    public ClientCsvDto(ClientCsv client) {
        this(
                client.getUserId(),
                client.getAllianceIndificationCode(),
                client.getAllianceName(),
                client.getAllianceSubDomain(),
                client.getStaffName(),
                client.getStaffNameKana(),
                client.getUrl(),
                client.getTel(),
                client.getEmergencyContact(),
                client.getZip(),
                client.getPrefectureId(),
                client.getAddress1(),
                client.getAddress2(),
                client.getName(),
                client.getKana(),
                client.getEmail(),
                client.getLastLogin(),
                client.getCreated(),
                client.getAgencyCode(),
                client.getRecruitmentCount() != null ? client.getRecruitmentCount() : 0,
                client.getDesignationCount() != null ? client.getDesignationCount() : 0,
                client.getRecruitmentEstablishmentCount() != null ? client.getRecruitmentEstablishmentCount() : 0,
                client.getDesignationEstablishmentCount() != null ? client.getDesignationEstablishmentCount() : 0,
                client.getUsageCorporateAbbreviation(),
                client.getCorporateAbbreviation(),
                client.getProfileCode(),
                client.getNewsletterReceiptFlg(),
                Byte.parseByte(client.getClientPaymentType()),
                client.getIndustryGroup(),
                client.getIndustryType(),
                client.getMaterialInIndustry()
        );
    }
}
