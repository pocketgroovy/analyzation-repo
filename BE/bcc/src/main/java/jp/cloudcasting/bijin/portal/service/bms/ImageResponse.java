package jp.cloudcasting.bijin.portal.service.bms;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImageResponse {

	public ImageResponse() {}
}