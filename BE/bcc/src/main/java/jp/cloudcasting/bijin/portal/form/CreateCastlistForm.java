package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.TagCastlist;
import jp.cloudcasting.bijin.portal.dto.TagCastlistDto;
import lombok.*;

/**
 * Castlist新規登録確認フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateCastlistForm extends RecordForm<TagCastlist, TagCastlistDto> {

    public CreateCastlistForm() {
        super(TagCastlist.class, TagCastlistDto.class);
    }

    Long tagId;

}
