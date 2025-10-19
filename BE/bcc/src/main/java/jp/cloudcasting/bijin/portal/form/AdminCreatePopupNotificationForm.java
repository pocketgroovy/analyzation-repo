package jp.cloudcasting.bijin.portal.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AdminCreatePopupNotificationForm {
	private Long id;

	private String title;

	private String image;

	private String leadSentence;

	private String linkName;

	private String url;

	private Boolean publicState;
}
