package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisMailExternalSystemDto {

    private String externalSystemMail;
    private String cloudCastingMail;
    private String profileCode;
    private String firstName;
    private String lastName;
}
