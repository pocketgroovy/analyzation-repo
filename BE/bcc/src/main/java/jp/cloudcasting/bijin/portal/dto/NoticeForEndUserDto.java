package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Notice;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class NoticeForEndUserDto {
    private String id;
    private String title;
    private String mainImg;
    private String detail;
    private Date startDisplayDatetime;
    private Date endDisplayDatetime;
    private byte genre;
    private byte categoryType;
    private Byte category;
    private String url;

    public NoticeForEndUserDto (Notice notice) {
        this(
                BigIntObfuscator.obfuscate(notice.getId()),
                notice.getTitle(),
                notice.getMainImg(),
                notice.getDetail(),
                notice.getStartDisplayDatetime(),
                notice.getEndDisplayDatetime(),
                notice.getGenre(),
                notice.getCategoryType(),
                notice.getCategory(),
                notice.getRelatedLinkUrl()
        );
    }
}
