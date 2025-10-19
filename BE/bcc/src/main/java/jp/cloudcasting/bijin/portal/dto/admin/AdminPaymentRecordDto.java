package jp.cloudcasting.bijin.portal.dto.admin;

import jp.cloudcasting.bijin.common.entity.AdminPaymentRecord;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.Date;

/**
 * クライアント DTO
 */
@Data
@AllArgsConstructor
@ToString
public class AdminPaymentRecordDto {

	private Long id;
    private String profileCode;
    private String name;
    private String address;
    private String part1;
    private String part2;
    private String part3;
    private String part4;
    private String part5;
    private String detail1;
    private String detail2;
    private String detail3;
    private String detail4;
    private String detail5;
    private String payment1;
    private String payment2;
    private String payment3;
    private String payment4;
    private String payment5;
    private String payment6;
    private String payment7;
    private String payment8;
    private String payment9;
    private String payment10;
    private String source1;
    private String source2;
    private String source3;
    private String source4;
    private String source5;
    private String source6;
    private String source7;
    private String source8;
    private String source9;
    private String source10;
    private String summary;
    private String myNumber;
    private String eraName;
    private String paymentYear;
    private String adminName;
    private String adminAddress;
    private String adminTel;
    private String adminCorporateNumber;
    private String taxOfficeNumber;
    private String referenceNumber;
    private String documentType;
    private Byte status;
    private Timestamp created;
    private Timestamp updated;
    
    public AdminPaymentRecordDto(AdminPaymentRecord record) {
    		this(
    				record.getProfileCode(),
    				record.getName(),
    				record.getAddress(),
    				record.getPart1(),
    				record.getPart2(),
    				record.getPart3(),
    				record.getPart4(),
    				record.getPart5(),
    				record.getDetail1(),
    				record.getDetail2(),
    				record.getDetail3(),
    				record.getDetail4(),
    				record.getDetail5(),
    				record.getPayment1(),
    				record.getPayment2(),
    				record.getPayment3(),
    				record.getPayment4(),
    				record.getPayment5(),
    				record.getPayment6(),
    				record.getPayment7(),
    				record.getPayment8(),
    				record.getPayment9(),
    				record.getPayment10(),
    				record.getSource1(),
    				record.getSource2(),
    				record.getSource3(),
    				record.getSource4(),
    				record.getSource5(),
    				record.getSource6(),
    				record.getSource7(),
    				record.getSource8(),
    				record.getSource9(),
    				record.getSource10(),
    				record.getSummary(),
    				record.getMyNumber(),
    				record.getEraName(),
    				record.getPaymentYear(),
    				record.getAdminName(),
    				record.getAdminAddress(),
    				record.getAdminTel(),
    				record.getAdminCorporateNumber(),
    				record.getTaxOfficeNumber(),
    				record.getReferenceNumber(),
    				record.getDocumentType(),
    				record.getStatus(),
    				record.getCreated(),
    				record.getUpdated()
    				);
    }
    
    public AdminPaymentRecordDto(
    		String profileCode,
    		String name,
    		String address,
    		String part1,
    		String part2,
		String part3,
		String part4,
		String part5,
		String detail1,
		String detail2,
		String detail3,
		String detail4,
		String detail5,
		String payment1,
		String payment2,
		String payment3,
		String payment4,
		String payment5,
		String payment6,
		String payment7,
		String payment8,
		String payment9,
		String payment10,
		String source1,
		String source2,
		String source3,
		String source4,
		String source5,
		String source6,
		String source7,
		String source8,
		String source9,
		String source10,
		String summary,
		String myNumber,
		String eraName,
		String paymentYear,
		String adminName,
		String adminAddress,
		String adminTel,
		String adminCorporateNumber,
		String taxOfficeNumber,
		String referenceNumber,
		String documentType,
		Byte status,
		Timestamp created,
		Timestamp updated
		) {
       this.profileCode = profileCode;
       this.name = name;
       this.address = address;
       this.part1 = part1;
       this.part2 = part2;
       this.part3 = part3;
       this.part4 = part4;
       this.part5 = part5;
       this.detail1 = detail1;
       this.detail2 = detail2;
       this.detail3 = detail3;
       this.detail4 = detail4;
       this.detail5 = detail5;
       this.payment1 = payment1;
       this.payment2 = payment2;
       this.payment3 = payment3;
       this.payment4 = payment4;
       this.payment5 = payment5;
       this.payment6 = payment6;
       this.payment7 = payment7;
       this.payment8 = payment8;
       this.payment9 = payment9;
       this.payment10 = payment10;
       this.source1 = source1;
       this.source2 = source2;
       this.source3 = source3;
       this.source4 = source4;
       this.source5 = source5;
       this.source6 = source6;
       this.source7 = source7;
       this.source8 = source8;
       this.source9 = source9;
       this.source10 = source10;
       this.summary = summary;
       this.myNumber = myNumber;
       this.eraName = eraName;
       this.paymentYear = paymentYear;
       this.adminName = adminName;
       this.adminAddress = adminAddress;
       this.adminTel = adminTel;
       this.adminCorporateNumber = adminCorporateNumber;
       this.taxOfficeNumber = taxOfficeNumber;
       this.referenceNumber = referenceNumber;
       this.documentType = documentType;
       this.status = status;
       this.created = created;
       this.updated = updated;
    }
}
