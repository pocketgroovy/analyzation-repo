package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.OrganizerDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.RandomStringUtils;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * オーガナイザー登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateOrganizerForm extends RecordForm<Client, OrganizerDto> {
	public CreateOrganizerForm() {
		super(Client.class, OrganizerDto.class);
	}

	@NotEmpty
	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String name;

	@NotEmpty
	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String kana;

	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_ALPHANUMERIC)
    @Length(max = Constants.User.PASS_MAX_LENGTH, min = Constants.User.PASS_MIN_LENGTH)
	private String password;

	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
    @Length(max = Constants.User.EMAIL_MAX_LENGTH)
	private String email;

	@NotEmpty
	@Length(max = Constants.User.NAME_MAX_LENGTH)
	private String staffName;

	@NotEmpty
	@Length(max = Constants.User.NAME_MAX_LENGTH)
	private String staffNameKana;

	@NotEmpty
	@Length(max = Constants.User.TEL_FAX_MAX_LENGTH)
	private String tel;

	@Length(max = Constants.User.TEL_FAX_MAX_LENGTH)
	private String fax;

	@NotEmpty
	@Length(max = Constants.User.ZIP_MAX_LENGTH)
	private String zip;

	@NotNull
	private byte prefectureId;

	@NotEmpty
	@Length(max = Constants.User.ADDRESS_MAX_LENGTH)
	private String address1;

	@Length(max = Constants.User.ADDRESS_MAX_LENGTH)
	private String address2;

	private String agencyCode = RandomStringUtils.randomAlphanumeric(4);
	
	private int castFeeRatio = Constants.Client.RATIO_MIN_SIZE;
	
	private boolean displayCastFeeFlg = true;
}