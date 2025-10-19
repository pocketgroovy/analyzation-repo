package jp.cloudcasting.bijin.portal.form;

import lombok.*;
import org.hibernate.validator.constraints.Length;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ClientDto;

/**
 * ディストリビューター編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminEditClientForm extends UserRecordForm<Client, ClientDto> {
	public AdminEditClientForm() {
		super(Client.class, ClientDto.class);
	}

	public AdminEditClientForm(Client src) {
		this();
		super.setUserValues(src.getUser());

		staffName = src.getStaffName();
		staffNameKana = src.getStaffNameKana();
		staffDivision = src.getStaffDivision();
		staffPosition = src.getStaffPosition();
		url = src.getUrl();
		tel = src.getTel();
		fax = src.getFax();
		zip = src.getZip();
		prefectureId = src.getPrefectureId();
		address1 = src.getAddress1();
		address2 = src.getAddress2();
		agencyId = src.getAgency().getId();
		usageCorporateAbbreviation = src.getUsageCorporateAbbreviation();
		allianceIndificationCode = src.getUser().getAllianceIndificationCode();
		corporateAbbreviation = src.getCorporateAbbreviation();
		identification1 = src.getIdentification1();
        identification2 = src.getIdentification2();
        identification1 = src.getIdentification3();
        identification2 = src.getIdentification4();
        emergencyContact = src.getEmergencyContact();
		testFlg = src.getTestFlg();
	}

	@Length(max = Constants.Client.NAME_MAX_LENGTH)
	private String staffName;

	@Length(max = Constants.Client.NAME_MAX_LENGTH)
	private String staffNameKana;

	@Length(max = Constants.Client.DIVISION_MAX_LENGTH)
	private String staffDivision;

	@Length(max = Constants.Client.POSITION_MAX_LENGTH)
	private String staffPosition;

	@Length(max = Constants.Client.ADDRESS_MAX_LENGTH)
	private String url;

	@Length(max = Constants.Client.TEL_FAX_MAX_LENGTH)
	private String tel;

	@Length(max = Constants.Client.TEL_FAX_MAX_LENGTH)
	private String fax;

	@Length(max = Constants.Client.ZIP_MAX_LENGTH)
	private String zip;

	private Byte prefectureId;

	@Length(max = Constants.Client.ADDRESS_MAX_LENGTH)
	private String address1;

	@Length(max = Constants.Client.ADDRESS_MAX_LENGTH)
	private String address2;

	private Agency agency;
	private Long agencyId;
	private Byte accountType;
	private Byte paymentType;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
    private String identification1;
    private String identification2;
    private String identification3;
    private String identification4;
    @Length(max = Constants.Client.EMERGENCY_CONTACT_MAX_LENGTH)
    private String emergencyContact;
    private Integer industryGroup;
    private Integer industryType;
    private Integer materialInIndustry;
    private String allianceIndificationCode;
	private Byte testFlg;
}
