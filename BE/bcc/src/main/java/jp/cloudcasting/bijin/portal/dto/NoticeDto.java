package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Notice;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
public class NoticeDto {
    private String id;
    private long version;
    private String title;
    private String mainImg;
    private String detail;
    private byte status;
    private Date startDisplayDatetime;
    private Date endDisplayDatetime;
    private byte genre;
    private byte categoryType;
    private Byte category;
    private Date registerDatetime;
    private String url;
    private List<String> targetPrefectures;
    private String targetPrefecturesBinarySwitchCsv;
    private Long targetCount;
    private byte targetUserType;

    public NoticeDto (Notice notice) {
        this(
                BigIntObfuscator.obfuscate(notice.getId()),
                notice.getVersion(),
                notice.getTitle(),
                notice.getMainImg(),
                notice.getDetail(),
                notice.getStatus(),
                notice.getStartDisplayDatetime(),
                notice.getEndDisplayDatetime(),
                notice.getGenre(),
                notice.getCategoryType(),
                notice.getCategory(),
                notice.getRegisterDatetime(),
                notice.getRelatedLinkUrl(),
                notice.getTargetPrefecturesBinarySwitchCsv() == null ? null : PrefectureHandler.getPrefecturesNameList(notice.getTargetPrefecturesBinarySwitchCsv()),
                notice.getTargetPrefecturesBinarySwitchCsv(),
                notice.getTargetCount(),
                notice.getTargetUserType()
        );
    }
}