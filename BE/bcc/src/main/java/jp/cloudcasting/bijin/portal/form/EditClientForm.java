package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Pattern;

/**
 * クライアント: アカウント情報編集
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditClientForm extends RecordForm<Client, ClientDto> {
    public EditClientForm() {
        super(Client.class, ClientDto.class);
    }

    public EditClientForm(Client src) {
        this();
        icon = src.getIcon();
    }

    @NotEmpty
    @Pattern(regexp = Constants.Input.REGEXP_EMAIL)
    @Length(max = Constants.Client.EMAIL_MAX_LENGTH,message = "メールアドレスは{max}" + ApiErrors.BIG_LENGTH)
    private String email;

    private long version;
    
    private String icon;

    private Byte newsletterReceiptFlg;

}
