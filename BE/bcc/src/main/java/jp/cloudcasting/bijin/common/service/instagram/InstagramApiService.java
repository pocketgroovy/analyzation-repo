package jp.cloudcasting.bijin.common.service.instagram;


import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Sns;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.SnsRepository;
import jp.cloudcasting.bijin.portal.dto.model.InstagramDetailDto;
import jp.cloudcasting.bijin.portal.form.model.InstagramSettingForm;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.util.EntityUtil;
import org.jinstagram.Instagram;
import org.jinstagram.auth.InstagramApi;
import org.jinstagram.auth.model.OAuthConfig;
import org.jinstagram.auth.model.Token;
import org.jinstagram.auth.model.Verifier;
import org.jinstagram.auth.oauth.InstagramService;
import org.jinstagram.entity.users.basicinfo.UserInfo;
import org.jinstagram.entity.users.basicinfo.UserInfoData;
import org.jinstagram.exceptions.InstagramException;
import org.jinstagram.utils.Preconditions;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * instagram 認証サービス
 */
@Service
public class InstagramApiService {

    @Autowired
    SnsRepository snsRepository;

    @Autowired
    InstagramSetting instagramSetting;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    DatabaseService databaseService;

    private InstagramService mInstagramService;


    public void signIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        InstagramApi api=new InstagramApi();
        Preconditions.checkEmptyString(instagramSetting.getApiid(),"You must provide an api key");
        Preconditions.checkEmptyString(instagramSetting.getApisecret(),"You must provide an api secret");
        mInstagramService = api.createService(new OAuthConfig(instagramSetting.getApiid(),instagramSetting.getApisecret(),instagramSetting.getHost() + instagramSetting.getCallback(),null,null));

        String authorizeUrl = mInstagramService.getAuthorizationUrl();

        response.sendRedirect(authorizeUrl);
    }

    public void getAccessToken(final long modelId, String code) {
        Verifier verifier = new Verifier(code);
        Token accessToken = mInstagramService.getAccessToken(verifier);

        String userId = "";
        String accessTokenValue = "";
        try {
            JSONObject json = new JSONObject(accessToken.getRawResponse());
            JSONObject user = json.getJSONObject("user");
            userId = user.getString("id");
            accessTokenValue = json.getString("access_token");
            update(modelId, userId, accessTokenValue);
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (InstagramException e) {
            e.printStackTrace();
        }
    }

    private void update(final long modelId, String userId,String accessTokenValue) throws InstagramException {
        Instagram instagram = new Instagram(accessTokenValue, instagramSetting.getApisecret(), instagramSetting.getApiid());
        UserInfo userInfo = instagram.getUserInfo(userId);
        UserInfoData userData = userInfo.getData();

        Model model = modelRepository.getOne(modelId);
        model.setInstagramFollowerCount(userData.getCounts().getFollowedBy());

        modelRepository.save(model);

        Sns sns = snsRepository.getOne(modelId);
        if(sns != null){
            sns.setInstagramAccessToken(accessTokenValue);
            sns.setInstagramAccountName(userData.getUsername());
            snsRepository.save(sns);
        }else{
            sns = new Sns(
                    modelId,
                    accessTokenValue,
                    userData.getUsername()
            );
            snsRepository.save(sns);
        }
    }

    public InstagramDetailDto settingData(InstagramSettingForm form, long id) {
        Model model = databaseService.getModel(id);
        EntityUtil.checkVersion(model.getUser(), form.getVersion());

        if(model.getSns() != null){
            model.getSns().setInstagramAccessToken(form.getInstagramName());
            model.getSns().setInstagramAccountName(form.getInstagramName());
        }else{
            Sns sns = new Sns(
                    model.getUserId(),
                    form.getInstagramName(),
                    form.getInstagramName()
            );
            snsRepository.save(sns);
        }
        model.setInstagramFollowerCount(form.getInstagramFollowerCount());

        return new InstagramDetailDto(modelRepository.save(model));
    }
}
