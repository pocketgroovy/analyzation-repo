package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.ModelSubProfile;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class SubProfileDto {

    private String protectorName;
    private String protectorAddress;
    private String protectorTel;
    private String protectorEmail;

    public SubProfileDto(ModelSubProfile subProfile) {

        this(
                subProfile.getProtectorName(),
                subProfile.getProtectorAddress(),
                subProfile.getProtectorTel(),
                subProfile.getProtectorEmail()
        );
    }
}
