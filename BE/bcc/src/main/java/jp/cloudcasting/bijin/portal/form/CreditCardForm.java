package jp.cloudcasting.bijin.portal.form;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.hibernate.validator.constraints.NotEmpty;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;

@Data
public class CreditCardForm {

    private String token;
    
    private String creditCompanyName;
}
