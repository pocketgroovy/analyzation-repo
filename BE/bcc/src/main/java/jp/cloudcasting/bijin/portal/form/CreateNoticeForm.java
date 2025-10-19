package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Notice;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.NoticeDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.Date;

@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateNoticeForm extends RecordForm<Notice, NoticeDto> {

    public CreateNoticeForm() {
        super(Notice.class, NoticeDto.class);
    }

    @NotEmpty
    @Length(max = Constants.Notice.TITLE_MAX_LENGTH)
    private String title;

    private String mainImg;

    @NotEmpty
    @Length(max = Constants.Notice.DETAIL_MAX_LENGTH)
    private String detail;

    private byte status = 1;

    private Date startDisplayDatetime = new Date();

    private Date endDisplayDatetime;

    private byte genre;

    private byte categoryType = 0;

    private Byte category = 1;

    @Length(max = Constants.Notice.URL_MAX_LENGTH)
    private String relatedLinkUrl;

    @NotEmpty
    private String targetPrefecturesBinarySwitchCsv;

    private Long TargetCount;

    private byte targetUserType;
}
