package jp.cloudcasting.bijin.common.service.facebook;

import com.github.scribejava.apis.FacebookApi;
import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.*;
import com.github.scribejava.core.oauth.OAuthService;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Sns;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.SnsRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * facebook 認証サービス
 */
@Service
public class FacebookService{
    private static final Token EMPTY_TOKEN = null;

    //permission scope
    private static final List<String> SCOPES = new ArrayList<String>(){
        private static final long serialVersionUID = 1L;
        {
            add("public_profile");
            add("user_birthday");
            add("email");
            add("user_friends");
        }
    };

    //API End point
    private static final String USER_PROFILE_API = "https://graph.facebook.com/v2.5/me";
    private static final String QUERY = "?fields=id,name,first_name,last_name,gender,birthday,email,friends";


    @Autowired
    FacebookSetting facebookSetting;

    @Autowired
    SnsRepository snsRepository;

    @Autowired
    ModelRepository modelRepository;

    public void signIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String secretState = "secret" + new Random().nextInt(999_999);
        request.getSession().setAttribute("SECRET_STATE", secretState);

        OAuthService service = new ServiceBuilder()
                .provider(FacebookApi.class)
                .apiKey(facebookSetting.getApiid())
                .apiSecret(facebookSetting.getApisecret())
                .callback(facebookSetting.getHost() + facebookSetting.getCallback())
                .scope(String.join(",", SCOPES))
                .state(secretState)
                .grantType("code")
                .connectTimeout(10)
                .build();

        String redirectURL = service.getAuthorizationUrl(EMPTY_TOKEN);

        response.sendRedirect(redirectURL);
    }

    public void getAccessToken(long userId, String code, String state, HttpServletRequest request, HttpServletResponse response) {

        String secretState = (String) request.getSession().getAttribute("SECRET_STATE");

        OAuthService service = new ServiceBuilder()
                .provider(FacebookApi.class)
                .apiKey(facebookSetting.getApiid())
                .apiSecret(facebookSetting.getApisecret())
                .callback(facebookSetting.getHost() + facebookSetting.getCallback())
                .build();

        final String requestUrl = USER_PROFILE_API + QUERY;

        final Verifier verifier = new Verifier(code);
        final Token accessToken = service.getAccessToken(EMPTY_TOKEN, verifier);

        final OAuthRequest oauthRequest = new OAuthRequest(Verb.GET, requestUrl, service);
        service.signRequest(accessToken, oauthRequest);

        final Response resourceResponse = oauthRequest.send();

        final JSONObject obj = new JSONObject(resourceResponse.getBody());
        final int friendsCount = obj.getJSONObject("friends").getJSONObject("summary").getInt("total_count");

        Model model = modelRepository.getOne(userId);
        model.setFacebookFriendCount(friendsCount);

        modelRepository.save(model);

        Sns sns = snsRepository.getOne(userId);
        if(sns != null){
            sns.setFacebookAccessToken(code);
            snsRepository.save(sns);
        }else{
            sns = new Sns(
                    userId,
                    null,
                    code,
                    null
            );
            snsRepository.save(sns);
        }
        request.getSession().setAttribute("FACEBOOK_ACCESS_TOKEN", accessToken);
    }
}
