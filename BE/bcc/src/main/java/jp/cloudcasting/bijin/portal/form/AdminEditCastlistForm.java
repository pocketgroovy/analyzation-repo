package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.TagCastlist;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.TagCastlistDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Pattern;
import java.util.Date;

/**
 * Castlist登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminEditCastlistForm extends RecordForm<TagCastlist, TagCastlistDto> {
    public AdminEditCastlistForm() {
        super(TagCastlist.class, TagCastlistDto.class);
    }

    private Long id;

    private Long tagId;

    @NotEmpty(message="urlコード" + ApiErrors.NOT_EMPTY)
    @Pattern(regexp = Constants.Input.REGEXP_ALPHANUMERIC)
    @Length(max = Constants.Castlist.URLCODE_MAX_LENGTH,min = Constants.Castlist.URLCODE_MIN_LENGTH,message = "urlコードは{min}以上{max}以内にする必要があります")
    private String urlCode;

    @Length(max = Constants.Castlist.NAME_MAX_LENGTH,message = "Castlist名は{max}以内にする必要があります")
    private String name;

    private String castgenreImage;
    private String headerImage;
    private String ogImage;

    @NotEmpty(message="キャストジャンルの説明文" + ApiErrors.NOT_EMPTY)
    @Length(max = Constants.Castlist.CAPTION_MAX_LENGTH,message = "キャストジャンルの説明文は{max}" + ApiErrors.BIG_LENGTH)
    private String caption;

    @NotEmpty(message="title" + ApiErrors.NOT_EMPTY)
    @Length(max = Constants.Castlist.TITLE_MAX_LENGTH,message = "titleは{max}" + ApiErrors.BIG_LENGTH)
    private String title;

    @NotEmpty(message="description" + ApiErrors.NOT_EMPTY)
    @Length(max = Constants.Castlist.DESCRIPTION_MAX_LENGTH,message = "descriptionは{max}" + ApiErrors.BIG_LENGTH)
    private String description;

    private Long rank;

    private Date postingStartDate;

    private Date postingEndDate;

    private Byte available;

    private Byte deleteFlag;
}
