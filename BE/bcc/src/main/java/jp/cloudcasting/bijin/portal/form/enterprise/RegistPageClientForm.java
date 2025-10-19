package jp.cloudcasting.bijin.portal.form.enterprise;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@ToString
public class RegistPageClientForm {
	
    public RegistPageClientForm() {
    }

    private String clientLogoImg;

    private String clientBackgroundImg;

    private String catchPhrase;

    private String aboutLede;

    private String clientAboutImg1;

    private String clientAboutImg2;
}