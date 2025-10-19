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
 * モデル詳細情報登録フォーム
 */
@Data
@ToString
public class CreateModelDetailForm {

	private String token;

	private Long id;

	private String performance;

	@NotEmpty
	private String experience;

	private boolean productionAffiliation;

	private String productionName;

	private String catchCopy;

	@Length(max = Constants.Model.MYAPPEAL_MAX_LENGTH,message = "自己PRは{max}" + ApiErrors.BIG_LENGTH)
	private String myAppeal;

	private String occupation;

	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
	@Length(max = Constants.Model.HEIGHT_MAX_LENGTH,message = "身長は{max}" + ApiErrors.BIG_LENGTH)
	private String height;

	@NotEmpty
	private String bmsImageHash1;

	@NotEmpty
	private String image2;

	private String image3;

	private String image4;

	@NotEmpty
	private String wishWorkPrefectureId;

    private Byte typeId;

	private String password;

	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
	@Length(max = Constants.Model.EMAIL_MAX_LENGTH,message = "メールアドレスは{max}" + ApiErrors.BIG_LENGTH)
	private String email;

	private String lastName;

	private String firstName;

	private String agencyCode;

	private Long organizerId;

}
