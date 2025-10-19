package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import lombok.Data;

@Data
public class CastInfoDto {

    private Long id;
    private String email;

    public CastInfoDto() {
    }

    public CastInfoDto(Long id, String email) {
        this.id = id;
        this.email = email;
    }
}