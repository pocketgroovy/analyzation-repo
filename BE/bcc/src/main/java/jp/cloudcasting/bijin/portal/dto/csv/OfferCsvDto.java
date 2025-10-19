package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.OfferManagementCsv;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class OfferCsvDto {
    private Long jobId;
    private Long clientId;
    private Long calClientId;
    private String agencyCode;
    private String name;
    private Byte jobType;
    private String jobName;
    private Byte status;
    private String clientName;
    private byte typeId;
    private String profileCode;
    private String url;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private String imageUsageNoLimit;
    private String acceptsSuggestions;
    private Date contentionStart;
    private Date contentionEnd;
    private String informationPlace;
    private String applicantCount;
    private Integer appearanceFee;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Date recruitmentStartDatetime;
    private Date recruitmentEndDatetime;
    private Date selectionAnnouncement;
    private Date registerDatetime;
    private Date transactionDatetime;
    private Date definitionWorkEndDatetime;
    private String remarks;
    private String genre;
    private Byte offerType; //HBLab 20210121 add offer type
    private Byte clientPaymentType;
    private String allianceSubdomain;
    private String allianceIndificationCode; //user.alliance_indification_code
    private Byte usageCorporateAbbreviation; //client.usage_corporate_abbreviation
    private String corporateAbbreviation; //client.corporate_abbreviation
    private Byte snsUsage; //offer_item.sns_usage
    private Integer snsPostCount; //offer_item.sns_post_count
    private String castName; //user.name
    private String agencyCodeCast; //model.agency_code
    private Date operationStartDatetime;
    private Date operationEndDatetime;


    public OfferCsvDto(OfferManagementCsv offer) {
        this(
                offer.getJobId(),
                offer.getClientId(),
                offer.getCalClientId(),
                offer.getAgencyCode()!=null ? offer.getAgencyCode() : "",
                offer.getName(),
                offer.getJobType(),
                offer.getJobName(),
                offer.getStatus(),
                offer.getClientName(),
                offer.getTypeId(),
                offer.getProfileCode(),
                offer.getUrl()!=null ? offer.getUrl() : "",
                offer.getImageUsageStart(),
                offer.getImageUsageEnd(),
                offer.getImageUsageNoLimit()!=null ? String.valueOf(offer.getImageUsageNoLimit()) : "",
                offer.getAcceptsSuggestions()!=null ? String.valueOf(offer.getAcceptsSuggestions()) : "",
                offer.getContentionStart(),
                offer.getContentionEnd(),
                offer.getInformationPlace(),
                offer.getApplicantCount()!=null ? String.valueOf(offer.getApplicantCount()) : "",
                offer.getAppearanceFee(),
                offer.getWorkStartDatetime(),
                offer.getWorkEndDatetime(),
                offer.getRecruitmentStartDatetime(),
                offer.getRecruitmentEndDatetime(),
                offer.getSelectionAnnouncement(),
                offer.getRegisterDatetime(),
                offer.getTransactionDatetime(),
                offer.getDefinitionWorkEndDatetime(),
                offer.getRemarks()!=null ? offer.getRemarks() : "",
                offer.getGenre(),
                offer.getOfferType(), //HBLab 20210121 add offer type
                Byte.parseByte(offer.getClientPaymentType()),
                offer.getAllianceSubdomain(),
                offer.getAllianceIndificationCode(),
                offer.getUsageCorporateAbbreviation(),
                offer.getCorporateAbbreviation(),
                offer.getSnsUsage(),
                offer.getSnsPostCount(),
                offer.getCastName(),
                offer.getAgencyCodeCast(),
                offer.getOperationStartDatetime(),
                offer.getOperationEndDatetime()
        );
    }
}
