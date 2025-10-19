package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Skill;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.SkillDto;

import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;
import java.util.Date;
import java.util.List;

/**
 * モデル: スキル設定編集フォーム
 */
@Data
@ToString
public class EditSkillForm {

    private String encId;
    private long userId;
    private String profileCode;

    @NotEmpty(message="ジャンル" + ApiErrors.NOT_EMPTY)
    private String skillGenreId;

    @NotEmpty(message="スキルタイトル" + ApiErrors.NOT_EMPTY)
    @Length(max = Constants.Skill.TITLE_MAX_LENGTH,message = "スキルタイトルは{max}" + ApiErrors.BIG_LENGTH)
    private String title;

    @NotEmpty(message="参考報酬" + ApiErrors.NOT_EMPTY)
    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    private String referencePrice;

    @NotEmpty(message="期間または回数" + ApiErrors.NOT_EMPTY)
    private String period;

    @NotEmpty(message="スキルの詳細" + ApiErrors.NOT_EMPTY)
    @Length(max = Constants.Skill.DETAIL_MAX_LENGTH,message = "スキルの詳細は{max}" + ApiErrors.BIG_LENGTH)
    private String detail;

    //@Pattern(regexp = Constants.Input.REGEXP_URL)
    private String achivementUrl;

    @Length(max = Constants.Skill.CAUTION_MAX_LENGTH,message = "注意事項は{max}" + ApiErrors.BIG_LENGTH)
    private String caution;

    private Byte pin;

}
