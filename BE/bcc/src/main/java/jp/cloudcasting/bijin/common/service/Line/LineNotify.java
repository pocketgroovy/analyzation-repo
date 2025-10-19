package jp.cloudcasting.bijin.common.service.Line;

import jp.cloudcasting.bijin.common.entity.SnsLight;
import jp.cloudcasting.bijin.common.repository.SnsRepository;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class LineNotify {

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    LineSetting setting;

    @Autowired
    SnsRepository snsRepository;

    //通知用APIを利用するためのアクセストークン取得に必要なcode取得
    public boolean getCode(HttpServletResponse response, final long userId) throws IOException {
        boolean result = false;

        try {
            String parameterString = "?response_type=code&" +
                    "client_id=" + setting.getClientid() + "&" +
                    "redirect_uri=" + setting.getRedirecturi() + "&" +
                    "scope=notify&" +
                    "state=" + userId;
            String sendUrl = setting.getCodeendpoint() + parameterString;
            response.sendRedirect(sendUrl);
            result = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 通知用APIを利用するためのアクセストークン取得に必要なcode取得
     * @param response
     * @param userId
     * @return
     * @throws IOException
     */
    public boolean getCodeEnterprise(HttpServletResponse response, final long userId) throws IOException {
        boolean result = false;

        try {
            String parameterString = "?response_type=code&" +
                    "client_id=" + setting.getClientid() + "&" +
                    "redirect_uri=" + setting.getEnterpriseredirecturi() + "&" +
                    "scope=notify&" +
                    "state=" + userId;
            String sendUrl = setting.getCodeendpoint() + parameterString;
            response.sendRedirect(sendUrl);
            result = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public String getAccessToken(String code) {
        //TODO:できればObjectで受け取れるようにしたい
        return getAccessTokenByLineAPI(code, setting.getRedirecturi());
    }

    public String getAccessTokenAtEnterprise(String code) {

        //TODO:できればObjectで受け取れるようにしたい
        return getAccessTokenByLineAPI(code, setting.getEnterpriseredirecturi());
    }

    private String getAccessTokenByLineAPI(String code, String redirectUri) {
        String accessToken = null;
        try {
            URL url = new URL(setting.getTokenendpoint());
            URLConnection uc = url.openConnection();
            uc.setDoOutput(true);//POST可能にする

            uc.addRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            OutputStream os = uc.getOutputStream();//POST用のOutputStreamを取得

            String postStr = "grant_type=authorization_code&" +
                "code=" + code + "&redirect_uri=" + redirectUri + "&" +
                "client_id=" + setting.getClientid() + "&" +
                "client_secret=" + setting.getClientsecret();//POSTするデータ
            PrintStream ps = new PrintStream(os);
            ps.print(postStr);//データをPOSTする
            ps.close();

            InputStream is = uc.getInputStream();//POSTした結果を取得
            String searchWord = "\"access_token\" : ";

            accessToken = inputStreamToString(is,searchWord);
        } catch (MalformedURLException e) {
            System.err.println("Invalid URL format: " + setting.getTokenendpoint());
        } catch (IOException e) {
            System.err.println("Can't connect to " + setting.getTokenendpoint());
        }
        return accessToken;
    }

    public boolean callEvent(String token, String message) {
        boolean result = false;
        try {
            message = replaceProcess(message);
            message = URLEncoder.encode(message, "UTF-8");
            URL url = new URL(setting.getNotifyendpoint());
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.addRequestProperty("Authorization",  "Bearer " + token);
            connection.setRequestMethod( "POST" );
            connection.addRequestProperty( "Content-Type", "application/x-www-form-urlencoded" );
            connection.setDoOutput( true );
            String parameterString = "message=" + message;
            PrintWriter printWriter = new PrintWriter(connection.getOutputStream());
            printWriter.print(parameterString);
            printWriter.close();
            connection.connect();

            int statusCode = connection.getResponseCode();
            if ( statusCode == 200 ) {
                result = true;
            } else {
                throw new Exception( "Error:(StatusCode)" + statusCode + ", " + connection.getResponseMessage() );
            }
            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    //InputStreamで受け取ったparamの値をStringに変換
    private String inputStreamToString(InputStream is,String searchParam) throws IOException {
        String paramValue = null;
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));

        String s = reader.lines().collect(Collectors.joining());
        reader.close();
        if (!s.isEmpty()){
            int i = s.lastIndexOf(searchParam);
            paramValue = s.substring(i + searchParam.length());
            paramValue = paramValue.replaceAll("\"","");
            paramValue = paramValue.replaceAll("}","");
            int rear = paramValue.indexOf(",") + 1;
            if(rear != 0){
                paramValue = paramValue.substring(0,rear - 1);
            }
        }
        return paramValue;
    }

    private String replaceProcess(String txt){
        txt = replaceAllRegex(txt, "\\\\", "￥");		// \
        return txt;
    }
    private String replaceAllRegex(String value, String regex, String replacement) {
        if ( value == null || value.length() == 0 || regex == null || regex.length() == 0 || replacement == null )
            return "";
        return Pattern.compile(regex).matcher(value).replaceAll(replacement);
    }

    //hblab add 29/04/2021 delete line access token
    public boolean deleteCode(SnsLight sns) {
        String contentType = "application/x-www-form-urlencoded";
        return callLineWorkAPI(setting.getRevokeandpoint(), "POST", contentType, sns);
    }

    //hblab add 29/04/2021 check line access token
    public boolean checkCode(SnsLight sns) {
        return callLineWorkAPI(setting.getStatusandpoint(), "GET", null, sns);
    }

    //hblab 20210506 call api line work 
    public boolean callLineWorkAPI(String uri, String method, String contentType, SnsLight sns){
        boolean result = false;
        try {
            URL url = new URL(uri);
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.addRequestProperty("Authorization",  "Bearer " + sns.getLineAccessToken());
            connection.setRequestMethod( method );
            if (contentType != null && contentType.trim().length() != 0){
                connection.addRequestProperty( "Content-Type", contentType );
            }
            connection.setDoOutput( true );
            connection.connect();

            int statusCode = connection.getResponseCode();
            if ( statusCode == 200 ) {
                result = true;
            } else if (statusCode == 401 && setting.getStatusandpoint().equals(uri)){
                snsRepository.updateLineAcessToken(sns.getModelId());
                sns.setLineAccessToken(null);
            } else {
                throw new Exception( "Error:(StatusCode)" + statusCode + ", " + connection.getResponseMessage() );
            }
            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            return result;
        }
    }
}
