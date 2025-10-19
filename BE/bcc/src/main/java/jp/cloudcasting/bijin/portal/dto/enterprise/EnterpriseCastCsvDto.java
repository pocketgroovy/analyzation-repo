package jp.cloudcasting.bijin.portal.dto.enterprise;

import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * モデル全プロフィール用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class EnterpriseCastCsvDto {

    private String name;
    private String profileCode;
    private String gender;
    private Date birthdate;
    private byte currentPrefecturesId;
    private Byte prefectureId;
    private String twitterName;
    private Integer twitterFollowerCount;
    private String instagramAccount;
    private Integer instagramFollowerCount;
    private String youtubeUrl;
    private String blogUrl;
    private Boolean mailMagazine;

}