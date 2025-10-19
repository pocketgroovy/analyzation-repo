package jp.cloudcasting.bijin.portal.form.admin;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class AdminEditProfileLimitedForm {

    private long allianceId;
    private String basicInfo;
    private String exclusiveInfo;

    public AdminEditProfileLimitedForm() {
    }

}