package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.dto.ModelProfileDto;
import lombok.*;

/**
 * モデルプロフィール画像登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class SaveProfileImageForm extends RecordForm<Model, ModelProfileDto> {
    public SaveProfileImageForm() {
        super(Model.class, ModelProfileDto.class);
    }

    public SaveProfileImageForm(Model src) {
        this();

        bmsImageHash1 = getBmsImageHash1();
        image2 = getImage2();
        image3 = getImage3();
        image4 = getImage4();

    }

    private String bmsImageHash1;

    private String image2;

    private String image3;

    private String image4;

}
