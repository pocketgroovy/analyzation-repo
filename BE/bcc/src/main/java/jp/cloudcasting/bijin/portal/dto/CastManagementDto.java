package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * モデル全プロフィール用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class CastManagementDto {
    private long userId;
    private String profileCode;
    private String bmsImageHash1;
    private String image2;
    private String image3;
    private String image4;
    private String occupation;
    private Date birthdate;
    private byte currentPrefecturesId;
    private short height;
    private byte bust;
    private byte waist;
    private byte hip;
    private String shoeSize;
    private Byte priority;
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
    private String email;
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
    private Integer averageResponseTime;
    private byte averageEvaluation;
    private int appointments;
    private Long organizerId;
    private String agencyCode;
    private Byte isOpenProfile;
    List<GenretagDto> genretags;
    private boolean hasLine;
    private String protectorName;
    private String protectorAddress;
    private String protectorTel;
    private String protectorEmail;
    private Timestamp created;
    private Timestamp lastLogin;
    private String twitterUrl;
    private String twitterName;
    private String instagramUrl;
    private String instagramAccount;
    private String catchCopy;
    private List<Long> castGenreIdList;
    private String wishWorkPrefectureId;
    private String country;

    public CastManagementDto(Model model) {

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
                model.getUser() != null ? model.getUser().getVersion() : null,
                model.getUser() != null ? model.getUser().getName() : null,
                model.getUser() != null ? model.getUser().getToken() : null,
                model.getUser() != null ? model.getUser().getEmail() : null,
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
                model.getUser() != null ? model.getUser().getUserStatus() : null,
                model.getUser() != null ? model.getUser().getTypeId() : null,
                model.getProductionAffiliation(),
                model.getProductionName(),
                model.getOccupationDetail(),
                model.getWeight(),
                model.getHasMarriage(),
                model.getHasChild(),
                model.getExperience(),
                model.getAverageResponseTime(),
                model.getAverageEvaluation(),
                model.getAppointments(),
                model.getUserByOrganizerId() != null ? model.getUserByOrganizerId().getId() : null,
                model.getAgencyCode(),
                model.getIsOpenProfile(),
                model.getUser().getUsergenretags() == null ? Collections.emptyList() : model.getUser().getUsergenretags().stream().filter(usergenretag -> {
                            return usergenretag.getUserid() == model.getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
                        }
                ).map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList()),
                (model.getSns() != null && model.getSns().getLineAccessToken() != null)  ? true : false,
                model.getSubProfile() != null ? model.getSubProfile().getProtectorName() : null,
                model.getSubProfile() != null ? model.getSubProfile().getProtectorAddress(): null,
                model.getSubProfile() != null ? model.getSubProfile().getProtectorTel(): null,
                model.getSubProfile() != null ? model.getSubProfile().getProtectorEmail(): null,
                model.getUser().getCreated(),
                model.getUser().getLastLogin(),
                model.getTwitterUrl(),
                model.getSns() != null ? model.getSns().getTwitterAccountName() : null,
                model.getInstagramUrl(),
                model.getInstagramAccount(),
                model.getCatchCopy(),
                getCastGenreList(model.getCastGenreList()),
                model.getWishWorkPrefectureId(),
                "JP"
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