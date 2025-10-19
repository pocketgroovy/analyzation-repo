package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * クライアント登録フォーム
 */
@Data
@ToString
public class ClientPasswordForm implements Serializable {
	     
	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_ALPHANUMERIC)
	@Length(max = Constants.User.PASS_MAX_LENGTH, min = Constants.User.PASS_MIN_LENGTH)
	private String password;

	@NotEmpty
	private String passwordConfirm;

}
