package jp.cloudcasting.bijin.portal.form.enterprise;

import java.sql.Timestamp;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * メッセージ登録フォーム
 */
@Data
@ToString
public class TagForm {

	private Integer id;
	private long createdBy;
	@NotEmpty
	@Length(max = 100)
	private String label;
	private String memo;
	private Timestamp createdAt;
	private Timestamp updatedAt;

	private String profileCodes;

	public TagForm() {};
}
