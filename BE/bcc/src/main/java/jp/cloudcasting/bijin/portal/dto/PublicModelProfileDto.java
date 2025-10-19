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
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * モデル公開プロフィール用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class PublicModelProfileDto implements PublicModelInterface {
    private long userId;
    private String profileCode;
    private String bmsImageHash1;
    private String image2;
    private String image3;
    private String image4;
    private String occupation;
    @JsonFormat(pattern="yyyy-MM-dd", timezone = TimeZoneConstants.ASIA_TOKYO)
    private Date birthdate;
    private byte currentPrefecturesId;
    private short height;
    private byte bust;
    private byte waist;
    private byte hip;
    private String shoeSize;
    private String performance;
    private String myAppeal;
    private String youtubeUrl;
    private Integer facebookFriendCount;
    private Integer twitterFollowerCount;
    private Integer instagramFollowerCount;
    private String instagramUrl;
    private String twitterUrl;
    private String blogUrl;
    private String name;
    private Byte prefectureId;
    private String gender;
    private Byte typeId;
    private Boolean productionAffiliation;
    private String productionName;
    private Short weight;
    private Boolean hasMarriage;
    private Boolean hasChild;
    private String experience;
    private byte averageEvaluation;
    private Integer averageResponseTime;
    private int appointments;
    private String catchCopy;
    private String modelPrice;
    private String influencerPrice;
    private String talentPrice;
    private String twitterName;
    private String instagramAccount;
    private SnsDto sns;
    List<GenretagDto> genretags;
    List<Long> castGenreIdList;
    private Byte isOpenProfile;
    private Long organizerId;

    private ProductionLogoDto logo;
    private String country;
    private String affiliatedProduction;

    public PublicModelProfileDto(Model model) {

        this(
                model.getUserId(),
                model.getProfileCode(),
                model.getBmsImageHash1(),
                model.getImage2(),
                model.getImage3(),
                model.getImage4(),
                model.getOccupation(),
                model.getBirthdate(),
                model.getCurrentPrefecturesId(),
                model.getHeight(),
                model.getBust(),
                model.getWaist(),
                model.getHip(),
                model.getShoeSize(),
                model.getPerformance(),
                model.getMyAppeal(),
                model.getYoutubeUrl(),
                model.getFacebookFriendCount(),
                model.getTwitterFollowerCount(),
                model.getInstagramFollowerCount(),
                model.getInstagramUrl(),
                model.getTwitterUrl(),
                model.getBlogUrl(),
                model.getUser().getName(),
                model.getPrefectureId(),
                model.getGender(),
                model.getUser().getTypeId(),
                model.getProductionAffiliation(),
                model.getProductionName(),
                model.getWeight(),
                model.getHasMarriage(),
                model.getHasChild(),
                model.getExperience(),
                model.getAverageEvaluation(),
                model.getAverageResponseTime(),
                model.getAppointments(),
                model.getCatchCopy(),
                model.getModelPrice(),
                model.getInfluencerPrice(),
                model.getTalentPrice(),
                model.getSns() != null ? model.getSns().getTwitterAccountName() : null,
                model.getInstagramAccount()!=null ? model.getInstagramAccount() : null,
                model.getSns() != null ? new SnsDto(model.getSns(), true) : null,
                model.getUser().getUsergenretags() == null ? Collections.emptyList() : model.getUser().getUsergenretags().stream().filter(usergenretag -> {
                            return usergenretag.getUserid() == model.getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
                        }
                ).map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList()),
        		getCastGenreList(model.getCastGenreList()),
                model.getIsOpenProfile(),
                model.getOrganizerId(),
                null,
                model.getCountry(),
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
