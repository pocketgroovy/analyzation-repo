package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.OrganizerDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * オーガナイザー編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditOrganizerForm extends UserRecordForm<Client, OrganizerDto> {
	public EditOrganizerForm() {
		super(Client.class, OrganizerDto.class);
	}

	public EditOrganizerForm(Client src) {
		this();
		super.setUserValues(src.getUser());

		staffName = src.getStaffName();
		staffNameKana = src.getStaffNameKana();
		url = src.getUrl();
		tel = src.getTel();
		fax = src.getFax();
		zip = src.getZip();
		prefectureId = src.getPrefectureId();
		address1 = src.getAddress1();
		address2 = src.getAddress2();
		displayCastFeeFlg = src.getDisplayCastFeeFlg();
		castFeeRatio = src.getcastFeeRatio();
		createCastListFlg = src.getCreateCastListFlg();
        castListImg = src.getCastListImg();
		testFlg = src.getTestFlg();
	}

	@Length(max = Constants.User.NAME_MAX_LENGTH)
	private String staffName;

	@Length(max = Constants.User.NAME_MAX_LENGTH)
	private String staffNameKana;

	@Length(max = Constants.User.URL_LENGTH)
	private String url;

	@Length(max = Constants.User.TEL_FAX_MAX_LENGTH)
	private String tel;

	@Length(max = Constants.User.TEL_FAX_MAX_LENGTH)
	private String fax;

	@Length(max = Constants.User.ZIP_MAX_LENGTH)
	private String zip;

	private byte prefectureId;

	@Length(max = Constants.User.ADDRESS_MAX_LENGTH)
	private String address1;

	@Length(max = Constants.User.ADDRESS_MAX_LENGTH)
	private String address2;

	private boolean deleteFlag;
	
	@Max(Constants.Client.RATIO_MAX_SIZE)
	@Min(Constants.Client.RATIO_MIN_SIZE)
	private int castFeeRatio;
	
	private boolean displayCastFeeFlg;

    private boolean createCastListFlg;

    private String castListImg;

    private Integer industryGroup;

    private Integer industryType;

    private Integer materialInIndustry;

	private Byte testFlg;
}
