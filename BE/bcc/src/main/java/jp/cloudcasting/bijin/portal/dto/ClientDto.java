package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.ClientLight;
import jp.cloudcasting.bijin.common.entity.ClientUseCount;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * クライアント DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientDto {
    private Long id;
    private String staffName;
    private String staffNameKana;
    private String staffDivision;
    private String staffPosition;
    private String url;
    private String tel;
    private String fax;
    private String zip;
    private Byte prefectureId;
    private String address1;
    private String address2;
    private Long agencyId;
    private String agencyName;
    private String agencyKana;
    private String agencyCode;
	private Long configId;
	private Byte paymentType;
	private Byte accountType;
    private Long version;
    private String name;
    private String kana;
    private String password;    
    private String email;     
    private Byte typeId;
    private Date lastLogin;
    private Byte userStatus;
    private String token;
	private Date created;
	private String allianceName;
	private String allianceIndificationCode;
	private Long allianceId;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
    private String identification1;
    private String identification2;
    private String icon;
    private String identification3;
    private String identification4;
	private int castFeeRatio;
	private int recruitmentCount;
	private int recruitmentEstablishmentCount;
	private int designationCount;
	private int designationEstablishmentCount;
	private Byte newsletterReceiptFlg;
	private String emergencyContact;
	private Integer industryGroup;
	private Integer industryType;
	private Integer materialInIndustry;
	private Byte testFlg;

	public ClientDto(Client client) {
    	this(
    			client.getUserId(),
        		client.getStaffName(),
        		client.getStaffNameKana(),
        		client.getStaffDivision(),
        		client.getStaffPosition(),
        		client.getUrl(),
        		client.getTel(),
        		client.getFax(),
        		client.getZip(),
        		client.getPrefectureId(),
        		client.getAddress1(),
        		client.getAddress2(),
        		null,
        		null,
        		null,
        		null,
				client.getSettlement().getConfigId(),
				client.getSettlement().getPaymentType(),
				client.getSettlement().getAccountType(),
        		client.getUser().getVersion(),
        		client.getUser().getName(),
        		client.getUser().getKana(),
        		client.getUser().getPassword(),
        		client.getUser().getEmail(),
        		client.getUser().getTypeId(),
        		client.getUser().getLastLogin(),
        		client.getUser().getUserStatus(),
        		client.getUser().getToken(),
				client.getUser().getCreated(),
				client.getUser().getAlliance() != null ? client.getUser().getAlliance().getName() : null,
				client.getUser().getAlliance() != null ? client.getUser().getAllianceIndificationCode(): null,
				client.getUser().getAlliance() != null ? client.getUser().getAllianceId(): null,
        		client.getUsageCorporateAbbreviation(),
        		client.getCorporateAbbreviation(),
        		client.getIdentification1(),
        		client.getIdentification2(),
        		client.getIcon(),
        		client.getIdentification3(),
        		client.getIdentification4(),
                client != null? client.getcastFeeRatio(): Constants.Client.RATIO_MAX_SIZE,
                client.getClientUseCount() != null ? client.getClientUseCount().getRecruitmentCount() : 0,
                client.getClientUseCount() != null ? client.getClientUseCount().getRecruitmentEstablishmentCount(): 0,
                client.getClientUseCount() != null ? client.getClientUseCount().getDesignationCount() : 0,
				client.getClientUseCount() != null ? client.getClientUseCount().getDesignationEstablishmentCount() : 0,
				client.getNewsletterReceiptFlg(),
				client.getEmergencyContact(),
				client.getIndustryGroup(),
				client.getIndustryType(),
				client.getMaterialInIndustry(),
				client.getTestFlg()
        );
    	if (client.getAgency() != null) {
            this.agencyId = client.getAgency().getId();
    	    this.agencyName = client.getAgency().getAgencyName();
    	    this.agencyKana = client.getAgency().getAgencyKana();
    	    this.agencyCode = client.getAgency().getAgencyCode();
    	}
    	
	}
	
	public ClientDto(ClientLight client) {
    	this(
    			client.getUserId(),
        		client.getStaffName(),
        		client.getStaffNameKana(),
        		client.getStaffDivision(),
        		client.getStaffPosition(),
        		client.getUrl(),
        		client.getTel(),
        		client.getFax(),
        		client.getZip(),
        		client.getPrefectureId(),
        		client.getAddress1(),
        		client.getAddress2(),
        		null,
        		null,
        		null,
        		null,
				null,
				null,
				null,
        		client.getUser().getVersion(),
        		client.getUser().getName(),
        		client.getUser().getKana(),
        		client.getUser().getPassword(),
        		client.getUser().getEmail(),
        		client.getUser().getTypeId(),
        		client.getUser().getLastLogin(),
        		client.getUser().getUserStatus(),
        		client.getUser().getToken(),
				client.getUser().getCreated(),
				client.getUser().getAlliance() != null ? client.getUser().getAlliance().getName() : null,
				null,
				null,
        		client.getUsageCorporateAbbreviation(),
        		client.getCorporateAbbreviation(),
        		client.getIdentification1(),
        		client.getIdentification2(),
        		client.getIcon(),
        		client.getIdentification3(),
        		client.getIdentification4(),
                client != null? client.getcastFeeRatio(): Constants.Client.RATIO_MAX_SIZE,
                0,
                0,
                0,
				0,
				client.getNewsletterReceiptFlg(),
				client.getEmergencyContact(),
				client.getIndustryGroup(),
				client.getIndustryType(),
				client.getMaterialInIndustry(),
				client.getTestFlg()
        );
    }
    
    public ClientDto(
    		Long id,
    		String staffName,
    		String staffNameKana,
    		String staffDivision,
    		String staffPosition,
    		String url,
    		String tel,
    		String fax,
    		String zip,
    		Byte prefectureId,
    		String address1,
    		String address2,
    		Long agencyId,
    		String agencyName,
    		String agencyKana,
    		String agencyCode,
    		Long configId,
    		Byte paymentType,
    		Byte accountType,
    		Long version,
    		String name,
    		String kana,
    		String password,    
    		String email,     
    		Byte typeId,
    		Date lastLogin,
    		Byte userStatus,
			String token,
			String allianceName,
			String allianceIndificationCode,
			Long allianceId,
    		Byte usageCorporateAbbreviation,
    		String corporateAbbreviation,
    		String identification1,
    		String identification2,
    		String icon,
			Integer industryGroup,
			Integer industryType,
			Integer materialInIndustry
    	) {
    	this.id = id;
    	this.staffName = staffName;
    	this.staffNameKana = staffNameKana;
    	this.staffDivision = staffDivision;
    	this.staffPosition = staffPosition;
    	this.url = url;
    	this.tel = tel;
    	this.fax = fax;
    	this.zip = zip;
    	this.prefectureId = prefectureId;
    	this.address1 = address1;
    	this.address2 = address2;
    	this.agencyId = agencyId;
    	this.agencyName = agencyName;
    	this.agencyKana = agencyKana;
    	this.agencyCode = agencyCode;
    	this.configId = configId;
    	this.paymentType = paymentType;
    	this.accountType = accountType;
    	this.version = version;
    	this.name = name;
    	this.kana = kana;
    	this.password = password;
    	this.email = email;
    	this.typeId = typeId;
    	this.lastLogin = lastLogin;
    	this.userStatus = userStatus;
		this.token = token;
		this.allianceName = allianceName;
		this.allianceIndificationCode = allianceIndificationCode;
		this.allianceId = allianceId;
    	this.usageCorporateAbbreviation = usageCorporateAbbreviation;
    	this.corporateAbbreviation = corporateAbbreviation;
    	this.identification1 = identification1;
    	this.identification2 = identification2;
    	this.icon = icon;
    	this.industryGroup = industryGroup;
    	this.industryType = industryType;
    	this.materialInIndustry = materialInIndustry;
    }

	public ClientDto(String name, String email) {
		this.name = name;
		this.email = email;
	}
}
