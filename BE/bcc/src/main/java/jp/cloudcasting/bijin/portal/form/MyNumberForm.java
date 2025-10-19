package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Pattern;

@Data
@ToString
public class MyNumberForm {

    @NotEmpty
    @Length(max = Constants.Client.CLIENT_NAME_MAX_LENGTH, message = "本名は{max}" + ApiErrors.BIG_LENGTH)
    private String name;

    @Length(max = 50, message = "プロフィールコードは{max}" + ApiErrors.BIG_LENGTH)
    private String profileCode;

    private String image1;

    private String image2;

    private String image3;

    private String image4;

}
