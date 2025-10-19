package jp.cloudcasting.bijin.portal.form.enterprise;

import java.util.Date;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;

import org.apache.commons.lang3.RandomStringUtils;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.ApiErrors;
import lombok.Data;
import lombok.ToString;

/**
 * production編集フォーム
 */
@Data
@ToString
public class EditEnterpriseProductionForm {
	public EditEnterpriseProductionForm() {
	}

	@Max(Constants.Client.RATIO_MAX_SIZE)
	@Min(Constants.Client.RATIO_MIN_SIZE)
	private int castFeeRatio;

	private boolean displayCastFeeFlg;
}
