package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.service.bms.*;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpEntity;

import org.joda.time.Years;
import org.joda.time.DateTime;

import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

@Service
public class BmsWrapperService {
	private static final String BCC_CLIENT_ID = "zl4hbow0n68c080w4os0o44ggcs48k48s4wsgogscwk0c8o4c";
	private static final String BCC_CLIENT_SECRET = "4c627ylq3ns4kgggogsgsk08ocgw88gswggwkgks4kkg4s4c8";
	private static final String BCC_NOUSER_CLIENT_ID = "em4m3mjz3l4ocsg8kgg8wow8ck0c8k0ks8gc440c84wokoc04";
	private static final String BCC_NOUSER_CLIENT_SECRET = "1y3i8cyim080oo08c4sk00kcsook4k4ggk0ow4k00oc44gc84c";
	private static final Map<String, Byte> BIJIN_PASS_LEVEL_STRING_TO_BYTE;

	static {
		Map<String, Byte> bijinPassLevelStringToByte = new HashMap<String, Byte>();
		bijinPassLevelStringToByte.put("entry", (byte) 0);
		bijinPassLevelStringToByte.put("beginner", (byte) 1);
		bijinPassLevelStringToByte.put("regular", (byte) 2);
		bijinPassLevelStringToByte.put("premium", (byte) 3);
		BIJIN_PASS_LEVEL_STRING_TO_BYTE = Collections.unmodifiableMap(bijinPassLevelStringToByte);
	}

	private String getToken(final String username, final String password) {
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("grant_type", "password");
		map.put("client_id", BCC_CLIENT_ID);
		map.put("client_secret", BCC_CLIENT_SECRET);
		map.put("scope", "query");
		map.put("username", username);
		map.put("password", password);

		RestTemplate restTemplate = new RestTemplate();
		TokenResponse tokenResponse = restTemplate.postForObject("https://auth.bijinand.co.jp/token", map, TokenResponse.class);

		return tokenResponse.getAccess_token();
	}

	private String getToken( /* No User */ ) {
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("grant_type", "client_credentials");
		map.put("client_id", BCC_NOUSER_CLIENT_ID);
		map.put("client_secret", BCC_NOUSER_CLIENT_SECRET);
		map.put("scope", "query");

		RestTemplate restTemplate = new RestTemplate();
		TokenResponse tokenResponse = restTemplate.postForObject("https://auth.bijinand.co.jp/token", map, TokenResponse.class);

		return tokenResponse.getAccess_token();
	}

	private ProfileResponse getProfileData(final String token) {
		RestTemplate restTemplate = new RestTemplate();
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
		HttpEntity entity = new HttpEntity(headers);
		ProfileResponse profileResponse = restTemplate.exchange("https://api.bijinand.co.jp/profile/me", HttpMethod.GET, entity, ProfileResponse.class).getBody();

		return profileResponse;
	}
	
	public ProfileResponse getProfileDataAll(final String profileCode) {
		final String masterToken = getToken();
		RestTemplate restTemplate = new RestTemplate();
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + masterToken);
		HttpEntity entity = new HttpEntity(headers);
		final String apiUrl = "https://api.bijinand.co.jp/guest/cc/profile/" + profileCode + ".json";
		ProfileResponse profileResponse = restTemplate.exchange(apiUrl , HttpMethod.GET, entity, ProfileResponse.class).getBody();

		return profileResponse;
	}
	
	private ImagePathResponse getImagePath(final String imageHash, final String token){
		RestTemplate restTemplateIm = new RestTemplate();
		HttpHeaders headersIm = new HttpHeaders();
		headersIm.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
		HttpEntity entityIm = new HttpEntity(headersIm);
		ImagePathResponse imagePathResponse = restTemplateIm.exchange("https://api.bijinand.co.jp/dashboard/image/" + imageHash, HttpMethod.GET, entityIm, ImagePathResponse.class).getBody();

		return imagePathResponse;
	}	
	
	public String getProfileImgUrl(final String imageHash, final String token){
		final ImagePathResponse imResponse = getImagePath(imageHash, token);
		String extStr, imUrl = null;
		if (imResponse.getExtension().equals("jpeg")){
			extStr = "jpg";
		} else {
			extStr = imResponse.getExtension();
		}
		imUrl = "http://img.bijinand.co.jp/" + imResponse.getPath() + "/original." + extStr; 
		
		return imUrl;
	}
	
	public AuthModelDto loginAndGetProfileData(final String email, final String password) {
		try {
			final String token = getToken(email, password);
			final ProfileResponse response = getProfileData(token);
			final byte passLevel = BIJIN_PASS_LEVEL_STRING_TO_BYTE.get(response.getBijin_pass_level());
			final byte age = (byte) Years.yearsBetween(DateTime.parse(response.getBirthday()), DateTime.now()).getYears();
			final String address = response.getPrefecture() + response.getCity();
			String imgUrl = null;

			if(response.getImage1() != null){

			imgUrl = getProfileImgUrl(response.getImage1(), token);

			}
						
			String height = response.getHeight();
			if(height == null){
				height = "0";
			}else if(height.length() > 3){
				height = "0";
			}
			return new AuthModelDto(email, response.getHash(), passLevel, response.getLastname_ja(), response.getFirstname_ja(), response.getNickname_ja(), age, response.getTel(), response.getZipcode(), address, Integer.parseInt(height), imgUrl,null,null, null, true, Constants.Client.RATIO_MAX_SIZE, false, null, null);
		} catch (HttpClientErrorException e) {
			return null;
		}
	}

	public boolean pushNotificationMessage( final String profileCode, String message, String publishAt, String expiresAt ){
		try{
			final String token = getToken();

			System.out.println( "-------------------- pushNotificationMessage --------------------" );

			if( profileCode == null || profileCode.isEmpty() ){
				System.out.println( "[ERROR]:pushNotificationMessage:empty profileCode" );
				return false;
			}

			if( message == null || message.isEmpty() ){
				System.out.println( "* message: default" );
				message = "New message was coming from CloudCasting.";
			}

			final String jsonMessage = message;
			final String jsonPublishAt = publishAt;
			final String jsonExpiresAt = expiresAt;

			HashMap< String, Object > mapRequestJson = new HashMap< String, Object >();
			mapRequestJson.put( "data", new HashMap< String, Object >(){{
					put( "title", jsonMessage );
					put( "url", "https://cloudcasting.jp/cast/login-form" );
					put( "type", "prof" );
					put( "tags", new String[]{ "_prof_" + profileCode } );
				}}
			);

			if( publishAt == null || publishAt.isEmpty() ){
				System.out.println( "* publishAt: none" );
				publishAt = "NULL";
			} else {
				( ( HashMap )mapRequestJson.get( "data" ) ).put( "publishAt", jsonPublishAt );
			}

			if( expiresAt == null || expiresAt.isEmpty() ){
				System.out.println( "* expireAt: none" );
				expiresAt = "NULL";
			} else {
				( ( HashMap )mapRequestJson.get( "data" ) ).put( "expiresAt", jsonExpiresAt );
			}

			System.out.println( "Request: " + publishAt + "(" + expiresAt + ")" + message );

			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.set( HttpHeaders.AUTHORIZATION, "Bearer " + token );
			HttpEntity entity = new HttpEntity( mapRequestJson, headers );
			NotificationResponse notificationResponse = restTemplate.exchange( "https://api.bijinand.co.jp/guest/cc/notification/create", HttpMethod.POST, entity, NotificationResponse.class ).getBody();

			System.out.println( "ResponseStatus: " + notificationResponse.getStatus() + " : " + notificationResponse.getCreated_at() + " : " + notificationResponse.getUpdated_at() );
			System.out.println( "-------------------- pushNotificationMessage --------------------" );

			return true;

		}catch( HttpClientErrorException e ){

			return false;

		}
	}
}
