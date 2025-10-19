package jp.cloudcasting.bijin.portal.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.cloudcasting.bijin.common.Constants.TimeZoneConstants;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * ログイン前閲覧モデル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ModelLimitDto {
    private long userId;
    private String name;
    private String profileCode;
    private String bmsImageHash1;
    @JsonFormat(pattern="yyyy-MM-dd", timezone = TimeZoneConstants.ASIA_TOKYO)
    private Date birthdate;
    private byte currentPrefecturesId;
    private short height;
    private String catchCopy;
    private List<Long> castGenreIdList;
    private String performance;
    private String myAppeal;
    private String gender;

    private ProductionLogoDto logo;
    private Byte prefectureId;
    private String country;
    private String twitterName;
    private Integer twitterFollowerCount;
    private String instagramAccount;
    private Integer instagramFollowerCount;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;
    private String extendWebsiteUrls;
    private String extendWebsiteFollowerCounts;

    public ModelLimitDto(Model model) {
        this(
                model.getUserId(),
                model.getUser().getName(),
                model.getProfileCode(),
                model.getBmsImageHash1(),
                model.getBirthdate(),
                model.getCurrentPrefecturesId(),
                model.getHeight(),
                model.getCatchCopy(),
                getCastGenreList(model.getCastGenreList()),
                model.getPerformance(),
                model.getMyAppeal(),
                model.getGender(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
                );
    }
    private static List<Long> getCastGenreList(List<CastGenreRelation> castGenreList) {
    	List<Long> resultList = new ArrayList<Long>();
    	for (CastGenreRelation entity : castGenreList) {
    		resultList.add(entity.getGenreId());
    	}
    	return resultList;
    }
}