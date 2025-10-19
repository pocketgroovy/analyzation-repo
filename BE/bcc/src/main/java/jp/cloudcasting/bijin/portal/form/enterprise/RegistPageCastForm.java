package jp.cloudcasting.bijin.portal.form.enterprise;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@ToString
public class RegistPageCastForm {
	
    public RegistPageCastForm() {
    }

    private boolean castRegistPrivateFlg;

    private boolean displayCastPanelFlg;
    
    private String castPanelImg;
}