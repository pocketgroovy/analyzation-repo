package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotNull;

/**
 * クライアント登録フォーム
 */
@Data
@ToString
public class CreateOfferRecommendForm {

	@NotNull
	private Long jobId;

	@NotNull
	private Long modelId;
}
