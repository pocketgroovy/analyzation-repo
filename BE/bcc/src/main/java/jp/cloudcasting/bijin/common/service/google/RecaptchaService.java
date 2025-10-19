package jp.cloudcasting.bijin.common.service.google;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class RecaptchaService {

    @Value("${recaptcha.secretKey}")
    private String recaptchaSecretKey;

    @Value("${recaptcha.score}")
    private Double recaptchaScore;

    public boolean verifyRecaptcha(String token) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/x-www-form-urlencoded");

        String url = "https://www.google.com/recaptcha/api/siteverify";
        String parameters = "secret=" + recaptchaSecretKey + "&response=" + token;
        HttpEntity<String> entity = new HttpEntity<>(parameters, headers);

        ResponseEntity<RecaptchaResponse> response = restTemplate.exchange(url, HttpMethod.POST, entity, RecaptchaResponse.class);
        RecaptchaResponse responseBody = response.getBody();

        if (responseBody != null && responseBody.isSuccess() && responseBody.getScore() >= recaptchaScore) {
            return true;
        } else {
            return false;
        }
    }
}
