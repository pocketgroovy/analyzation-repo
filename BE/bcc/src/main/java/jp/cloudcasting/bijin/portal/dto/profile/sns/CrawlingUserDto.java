package jp.cloudcasting.bijin.portal.dto.profile.sns;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CrawlingUserDto {

    private CrawlingInstagramDto instagram;
    private CrawlingYoutubeDto youtube;
    private CrawlingTwitterDto twitter;
    private CrawlingTiktokDto tiktok;
    private Date createDate;

}
