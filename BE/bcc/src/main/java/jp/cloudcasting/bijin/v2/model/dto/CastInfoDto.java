package jp.cloudcasting.bijin.v2.model.dto;

import java.util.Objects;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import jp.cloudcasting.bijin.v2.util.StringUtils;
import lombok.Data;

@Data
public class CastInfoDto {

    private String firstName;
    private String lastName;
    private String firstNameKana;
    private String lastNameKana;
    private String zipcode;
    private String prefectureName;
    private String address;
    private Boolean inProduction;

    public CastInfoDto(
        String firstName,
        String lastName,
        String firstNameKana,
        String lastNameKana,
        String zipcode,
        Byte prefectureName,
        String address1,
        String address2,
        Long organizerId
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.firstNameKana = firstNameKana;
        this.lastNameKana = lastNameKana;
        this.zipcode = zipcode;
        this.prefectureName = PrefectureHandler.getPrefectureName(prefectureName);
        this.address = StringUtils.formatStr(address1) + StringUtils.formatStr(address2);
        this.inProduction = Objects.nonNull(organizerId);
    }
}
