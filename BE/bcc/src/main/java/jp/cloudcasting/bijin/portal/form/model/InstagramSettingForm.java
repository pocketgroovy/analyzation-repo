package jp.cloudcasting.bijin.portal.form.model;

import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@ToString
public class InstagramSettingForm {

    private long id;
    private long version;

    @NotEmpty
    @Length(max = 255)
    private String instagramName;

    @NotEmpty
    @Length(max = 9)
    private Integer instagramFollowerCount;
}
