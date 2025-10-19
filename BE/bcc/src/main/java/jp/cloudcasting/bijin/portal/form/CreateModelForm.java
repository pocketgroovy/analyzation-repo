package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.sql.Date;

/**
 * モデル登録フォーム
 */
@Data
@ToString
public class CreateModelForm implements Serializable {

	private String token;

	private Long id;

	@NotEmpty
	@Length(max = Constants.Model.NAME_MAX_LENGTH,message = "ニックネームは{max}" + ApiErrors.BIG_LENGTH)
	private String nickName;

	@NotEmpty
	@Length(max = Constants.Model.NAME_MAX_LENGTH,message = "姓は{max}" + ApiErrors.BIG_LENGTH)
	private String lastName;

	@NotEmpty
	@Length(max = Constants.Model.NAME_MAX_LENGTH,message = "名は{max}" + ApiErrors.BIG_LENGTH)
	private String firstName;

	@NotEmpty
	@Length(max = Constants.Model.NAME_MAX_LENGTH,message = "セイは{max}" + ApiErrors.BIG_LENGTH)
	private String lastNameKana;

	@NotEmpty
	@Length(max = Constants.Model.NAME_MAX_LENGTH,message = "メイは{max}" + ApiErrors.BIG_LENGTH)
	private String firstNameKana;

//	@Pattern(regexp = Constants.Input.REGEXP_ZIPNUMERIC)
	@NotEmpty
	@Length(max = Constants.Model.ZIP_MAX_LENGTH,message = "郵便番号は{max}" + ApiErrors.BIG_LENGTH)
	private String zip;

	@NotEmpty
	@Length(max = Constants.Model.ADDRESS_MAX_LENGTH,message = "住所は{max}" + ApiErrors.BIG_LENGTH)
	private String address1;

	@Length(max = Constants.Model.ADDRESS_MAX_LENGTH,message = "マンション名・部屋番号は{max}" + ApiErrors.BIG_LENGTH)
	private String address2;

	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
	@Length(max = Constants.Model.TEL_FAX_MAX_LENGTH,message = "電話番号は{max}" + ApiErrors.BIG_LENGTH)
	private String tel;

	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
	@Length(max = Constants.Model.HEIGHT_MAX_LENGTH,message = "身長は{max}" + ApiErrors.BIG_LENGTH)
	private String height;

	private String occupation;

	@NotEmpty
	@Length(max = Constants.Model.MYAPPEAL_MAX_LENGTH,message = "自己PRは{max}" + ApiErrors.BIG_LENGTH)
	private String myAppeal;

	@NotEmpty
	private String gender;

	@NotEmpty
	private String experience;

    private String performance;

	private boolean production;

	private Byte currentPrefectureId;

	private Byte prefectureId;

    private Byte typeId;

	private Date birthdate;

	private String password;

	private String bmsImageHash1;

//	private MultipartFile image;

//	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
	@Length(max = Constants.Model.EMAIL_MAX_LENGTH,message = "メールアドレスは{max}" + ApiErrors.BIG_LENGTH)
	private String email;

	private String agencyCode;

	private Long organizerId;

	// 親権者情報
	private ProtectorForm subProfileForm;

}
