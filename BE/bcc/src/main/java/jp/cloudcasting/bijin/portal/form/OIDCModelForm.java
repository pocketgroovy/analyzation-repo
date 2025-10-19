package jp.cloudcasting.bijin.portal.form;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OIDCModelForm implements Serializable {
    private String uidHashed;
    private String email;
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private String zip;
    private Byte preference;
    private String userAddress;
    private String tel;
    private Integer birthYear;
    private Integer birthMonth;
    private Integer birthDay;
    private Integer age;

    public OIDCModelForm(Map<String, Object> userInfo){
        this(
                userInfo.get("uidHashed") != null ? (String) userInfo.get("uidHashed") : null,
                userInfo.get("email") != null ? (String) userInfo.get("email") : null,
                userInfo.get("lastName") != null ? (String) userInfo.get("lastName") : null,
                userInfo.get("firstName") != null ? (String) userInfo.get("firstName") : null,
                userInfo.get("lastNameKana") != null ? (String) userInfo.get("lastNameKana") : null,
                userInfo.get("firstNameKana") != null ? (String) userInfo.get("firstNameKana") : null,
                userInfo.get("zip") != null ? (String) userInfo.get("zip") : null,
                userInfo.get("preference") != null ? Byte.parseByte((String) userInfo.get("preference")) : null,
                userInfo.get("userAddress") != null ? (String) userInfo.get("userAddress") : null,
                userInfo.get("tel") != null ? (String) userInfo.get("tel") : null,
                userInfo.get("birthYear") != null ? ((Double) userInfo.get("birthYear")).intValue(): null,
                userInfo.get("birthMonth") != null ? ((Double) userInfo.get("birthMonth")).intValue() : null,
                userInfo.get("birthDay") != null ? ((Double) userInfo.get("birthDay")).intValue() : null,
                userInfo.get("age") != null ? ((Double) userInfo.get("age")).intValue() : null
        );
    }
}
