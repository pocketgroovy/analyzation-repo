package jp.cloudcasting.bijin.portal.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.cloudcasting.bijin.common.Constants.TimeZoneConstants;
import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * モデル全プロフィール用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ModelProfileDto {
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
    private byte priority;
    private String specialSkill;
    private Boolean hasModelExperience;
    private Boolean hasActingExperience;
    private String performance;
    private String myAppeal;
    private String youtubeUrl;
    private Integer facebookFriendCount;
    private Integer twitterFollowerCount;
    private Integer instagramFollowerCount;
    private String blogUrl;
    private Long version;
    private String name;
    private String token;
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private Byte prefectureId;
    private String zip;
    private String address1;
    private String address2;
    private String tel;
    private String gender;
    private Byte userStatus;
    private Byte typeId;
    private Boolean productionAffiliation;
    private String productionName;
    private String occupationDetail;
    private Short weight;
    private Boolean hasMarriage;
    private Boolean hasChild;
    private String experience;
    private byte averageEvaluation;
    private Integer averageResponseTime;
    private int appointments;
    private SnsDto sns;
    List<GenretagDto> genretags;
    private SubProfileDto subProfile;
    private Byte isOpenProfile;
    private Boolean popupDisplayFlag;
    private String catchCopy;
    private String instagramAccount;
    private String wishWorkPrefectureId;
    private List<Long> castGenreIdList;
    private String twitterName;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;

    private ProductionLogoDto logo;
    private String agencyCode;
    private Boolean hasLinkedOP;
    private List<ExtendWebsite> extendWebsite;
    private String country;
    private Boolean mailMagazine;

    public ModelProfileDto(Model model) {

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
                model.getPriority(),
                model.getSpecialSkill(),
                model.getHasModelExperience(),
                model.getHasActingExperience(),
                model.getPerformance(),
                model.getMyAppeal(),
                model.getYoutubeUrl(),
                model.getFacebookFriendCount(),
                model.getTwitterFollowerCount(),
                model.getInstagramFollowerCount(),
                model.getBlogUrl(),
                model.getUser().getVersion(),
                model.getUser().getName(),
                model.getUser().getToken(),
                model.getLastName(),
                model.getFirstName(),
                model.getLastNameKana(),
                model.getFirstNameKana(),
                model.getPrefectureId(),
                model.getZip(),
                model.getAddress1(),
                model.getAddress2(),
                model.getTel(),
                model.getGender(),
                model.getUser().getUserStatus(),
                model.getUser().getTypeId(),
                model.getProductionAffiliation(),
                model.getProductionName(),
                model.getOccupationDetail(),
                model.getWeight(),
                model.getHasMarriage(),
                model.getHasChild(),
                model.getExperience(),
                model.getAverageEvaluation(),
                model.getAverageResponseTime(),
                model.getAppointments(),
                model.getSns() != null ? new SnsDto(model.getSns()) : null,
                model.getUser().getUsergenretags() == null ? Collections.emptyList() : model.getUser().getUsergenretags().stream().filter(usergenretag -> {
                            return usergenretag.getUserid() == model.getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
                        }
                ).map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList()),
                model.getSubProfile() != null ? new SubProfileDto(model.getSubProfile()) : null,
                model.getIsOpenProfile(),
                model.getPopupDisplayFlag(),
                model.getCatchCopy(),
                model.getInstagramAccount(),
                model.getWishWorkPrefectureId(),
                getCastGenreList(model.getCastGenreList()),
                model.getSns() != null ? model.getSns().getTwitterAccountName() : null,
                model.getSns() != null ? model.getSns().getYoutubeChannelUrl() : null,
                model.getSns() != null ? model.getSns().getYoutubeChannelRegisteredCount() : null,
                model.getSns() != null ? model.getSns().getTiktokUserId() : null,
                model.getSns() != null ? model.getSns().getTiktokFollowerCount() : null,
                null,
                model.getAgencyCode() != null ? model.getAgencyCode() : null,
                null,
                null,
                model.getCountry(),
                model.getMailMagazine()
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
