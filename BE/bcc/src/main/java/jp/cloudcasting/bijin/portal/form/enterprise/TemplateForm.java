package jp.cloudcasting.bijin.portal.form.enterprise;

import java.sql.Timestamp;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import jp.cloudcasting.bijin.portal.ApiErrors;

/**
 * テンプレート登録フォーム
 */
@Data
@ToString
public class TemplateForm {

	private Integer id;
	private long createdBy;
	@NotEmpty(message="タイトル" + ApiErrors.NOT_EMPTY)
	@Length(max = 100, message = "タイトルは{max}" + ApiErrors.BIG_LENGTH)
	private String title;
	@NotEmpty(message="テンプレート内容" + ApiErrors.NOT_EMPTY)
	@Length(max = 2000, message = "テンプレート内容は{max}" + ApiErrors.BIG_LENGTH)
	private String template;

	public TemplateForm() {};
}
