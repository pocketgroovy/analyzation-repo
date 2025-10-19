package jp.cloudcasting.bijin.portal.service.bms;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProfileResponse {
	private String hash;
	private String bijin_pass_level;
	private String lastname_ja;
	private String firstname_ja;
	private String nickname_ja;
	private String birthday;
	private String tel;
	private String zipcode;
	private String prefecture;
	private String city;
	private String height;
	private String image1;

	public ProfileResponse() {}
}
