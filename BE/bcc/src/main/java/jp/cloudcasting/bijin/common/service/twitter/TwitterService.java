package jp.cloudcasting.bijin.common.service.twitter;

import com.github.scribejava.apis.TwitterApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.*;
import com.github.scribejava.core.oauth.OAuthService;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Sns;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.SnsRepository;
import jp.cloudcasting.bijin.portal.dto.ModelProfileDto;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * twitter 認証サービス
 */
@Service
public class TwitterService{
    @Autowired
    TwitterSetting twitterSetting;

    @Autowired
    SnsRepository snsRepository;

    @Autowired
    ModelRepository modelRepository;

    /**
     * SNS連携時の認証
     */
    public void signIn(HttpServletRequest request, HttpServletResponse response) throws IOException {

        OAuthService service = new ServiceBuilder()
                .provider(TwitterApi.Authenticate.class)
                .apiKey(twitterSetting.getApikey())
                .apiSecret(twitterSetting.getApisecret())
                .callback(twitterSetting.getHost() + twitterSetting.getCallback())
                .build();

        Token requestToken = service.getRequestToken();
        String redirectURL = service.getAuthorizationUrl(requestToken);

        response.sendRedirect(redirectURL);
    };

    /**
     * SNS連携後に情報を取得
     */
    public void update(long userId ,String oauth_token, String oauth_verifier, HttpServletRequest request, HttpServletResponse response){
        OAuthService service = new ServiceBuilder()
                .provider(TwitterApi.Authenticate.class)
                .apiKey(twitterSetting.getApikey())
                .apiSecret(twitterSetting.getApisecret())
                .callback(twitterSetting.getHost() + twitterSetting.getCallback())
                .build();

        final Verifier verifier = new Verifier(oauth_verifier);
        final Token requestToken = new Token(oauth_token, oauth_verifier);
        final Token accessToken = service.getAccessToken(requestToken, verifier);

        final OAuthRequest oauthRequest = new OAuthRequest(Verb.GET, "https://api.twitter.com/1.1/account/verify_credentials.json", service);
        service.signRequest(accessToken, oauthRequest);

        final Response resourceResponse = oauthRequest.send();

        final JSONObject obj = new JSONObject(resourceResponse.getBody());

        String userName = obj.getString("screen_name");
        int followersCount = obj.getInt("followers_count");

        Model model = modelRepository.getOne(userId);
        model.setTwitterFollowerCount(followersCount);

        modelRepository.save(model);

        Sns sns = snsRepository.getOne(userId);
        if(sns != null){
            sns.setTwitterAccessToken(accessToken.getToken());
            sns.setTwitterAccessTokenSecret(accessToken.getSecret());
            sns.setTwitterAccountName(userName);
            snsRepository.save(sns);
        }else{
            sns = new Sns(
                userId,
                accessToken.getToken(),
                accessToken.getSecret(),
                userName
            );
            snsRepository.save(sns);
        }

        request.getSession().setAttribute("TWITTER_ACCESS_TOKEN", accessToken);
    }

//    /**
//     * SNS連携後に情報を取得
//     */
    public void upd(Model model){
        OAuthService service = new ServiceBuilder()
                .provider(TwitterApi.Authenticate.class)
                .apiKey(twitterSetting.getApikey())
                .apiSecret(twitterSetting.getApisecret())
                .callback(twitterSetting.getHost() + twitterSetting.getCallback())
                .build();

        final Token accessToken = new Token(model.getSns().getTwitterAccessToken(),model.getSns().getTwitterAccessTokenSecret());

        final OAuthRequest oauthRequest = new OAuthRequest(Verb.GET, "https://api.twitter.com/1.1/account/verify_credentials.json", service);
        service.signRequest(accessToken, oauthRequest);

        final Response resourceResponse = oauthRequest.send();

        final JSONObject obj = new JSONObject(resourceResponse.getBody());
        int followersCount = obj.getInt("followers_count");

        model.setTwitterFollowerCount(followersCount);

        modelRepository.save(model);
    }

	/**
	 * twitter連携解除（accessTokenなど削除）
	 * @param userId
	 */
	public ModelProfileDto signOut(long userId) {

		Model model = modelRepository.getOne(userId);
		model.setTwitterFollowerCount(null);
		model.getSns().setTwitterAccessToken(null);
		model.getSns().setTwitterAccessTokenSecret(null);
		model.getSns().setTwitterAccountName(null);

		return new ModelProfileDto(modelRepository.save(model));
	}
}
