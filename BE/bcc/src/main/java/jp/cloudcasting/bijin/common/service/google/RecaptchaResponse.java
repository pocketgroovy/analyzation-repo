package jp.cloudcasting.bijin.common.service.google;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class RecaptchaResponse {
    private boolean success;
    private String challenge_ts;
    private Double score;
    private String hostname;
    private String action;
    @JsonProperty("error-codes")
    private List<String> errorCodes;



}
