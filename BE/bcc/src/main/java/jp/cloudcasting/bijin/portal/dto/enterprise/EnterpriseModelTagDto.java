package jp.cloudcasting.bijin.portal.dto.enterprise;

import java.util.List;
import javax.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import jp.cloudcasting.bijin.common.crypto.Crypto;

/**
 * モデルタグ
 */
@Data
@ToString
public class EnterpriseModelTagDto implements java.io.Serializable {

    private Long id;
    private String email;
    private String name;
    private String lineAccessToken;

    public EnterpriseModelTagDto(
            Long id,
            String email,
            String name,
            String lineAccessToken
    ) {
        this.id = id;
        this.email = Crypto.decrypt(email);
        this.name = name;
        this.lineAccessToken = lineAccessToken;
    }

    public String toLog() {
        String log = "================" + System.lineSeparator();
        log += "ID: " + id + System.lineSeparator();
        log += "Email: " + email + System.lineSeparator();
        log += "Name: " + name + System.lineSeparator();
        log += "Line Access Token: " + lineAccessToken + System.lineSeparator();
        log += "================" + System.lineSeparator();

        return log;
    }

}