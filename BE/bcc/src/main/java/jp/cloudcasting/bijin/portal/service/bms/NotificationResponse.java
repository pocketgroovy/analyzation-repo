package jp.cloudcasting.bijin.portal.service.bms;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@JsonIgnoreProperties( ignoreUnknown = true )
public class NotificationResponse{

	private String status;
	private String title;
	private String url;
	private String publish_at;
	private String expires_at;
	private String created_at;
	private String updated_at;

	public NotificationResponse() {}
}
