package jp.cloudcasting.bijin.portal.dto.enterprise;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.cloudcasting.bijin.common.Constants.TimeZoneConstants;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseTagsDto;
import jp.cloudcasting.bijin.portal.util.ProfileUtil;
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
public class EnterpriseCastManagementDto {
    private long userId;
    private String profileCode;
    private String bmsImageHash1;
    private String image2;
    private String image3;
    private String image4;
    private String occupation;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = TimeZoneConstants.ASIA_TOKYO)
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
    private List<EnterpriseTagsDto> tags;
    private String lineAccessToken;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;
    private boolean entryAbleProfileFlg;
    List<ExtendWebsite> extendWebsites;
    private String country;

    public EnterpriseCastManagementDto(
        long userId,
        String profileCode,
        String bmsImageHash1,
        String image2,
        String image3,
        String image4,
        String occupation,
        Date birthdate,
        byte currentPrefecturesId,
        short height,
        byte bust,
        byte waist,
        byte hip,
        String shoeSize,
        Byte priority,
        String specialSkill,
        Boolean hasModelExperience,
        Boolean hasActingExperience,
        String performance,
        String myAppeal,
        String youtubeUrl,
        Integer facebookFriendCount,
        Integer twitterFollowerCount,
        Integer instagramFollowerCount,
        String blogUrl,
        Long version,
        String name,
        String token,
        String email,
        String lastName,
        String firstName,
        String lastNameKana,
        String firstNameKana,
        Byte prefectureId,
        String zip,
        String address1,
        String address2,
        String tel,
        String gender,
        Byte userStatus,
        Byte typeId,
        Boolean productionAffiliation,
        String productionName,
        String occupationDetail,
        Short weight,
        Boolean hasMarriage,
        Boolean hasChild,
        String experience,
        Integer averageResponseTime,
        byte averageEvaluation,
        int appointments,
        Long organizerId,
        String agencyCode,
        Byte isOpenProfile,
        List<GenretagDto> genretags,
        boolean hasLine,
        String protectorName,
        String protectorAddress,
        String protectorTel,
        String protectorEmail,
        Timestamp created,
        Timestamp lastLogin,
        String twitterUrl,
        String twitterName,
        String instagramUrl,
        String instagramAccount,
        String catchCopy,
        List<Long> castGenreIdList,
        String wishWorkPrefectureId,
        List<EnterpriseTagsDto> tags,
        String lineAccessToken,
        String youtubeChannelUrl,
        Integer youtubeChannelRegisteredCount,
        String tiktokUserId,
        Integer tiktokFollowerCount,
        List<ExtendWebsite> extendWebsites,
        String country
    ) {
        this.userId = userId;
        this.profileCode = profileCode;
        this.bmsImageHash1 = bmsImageHash1;
        this.image2 = image2;
        this.image3 = image3;
        this.image4 = image4;
        this.occupation = occupation;
        this.birthdate = birthdate;
        this.currentPrefecturesId = currentPrefecturesId;
        this.height = height;
        this.bust = bust;
        this.waist = waist;
        this.hip = hip;
        this.shoeSize = shoeSize;
        this.priority = priority;
        this.specialSkill = specialSkill;
        this.hasModelExperience = hasModelExperience;
        this.hasActingExperience = hasActingExperience;
        this.performance = performance;
        this.myAppeal = myAppeal;
        this.youtubeUrl = youtubeUrl;
        this.facebookFriendCount = facebookFriendCount;
        this.twitterFollowerCount = twitterFollowerCount;
        this.instagramFollowerCount = instagramFollowerCount;
        this.blogUrl = blogUrl;
        this.version = version;
        this.name = name;
        this.token = token;
        this.email = email;
        this.lastName = lastName;
        this.firstName = firstName;
        this.lastNameKana = lastNameKana;
        this.firstNameKana = firstNameKana;
        this.prefectureId = prefectureId;
        this.zip = zip;
        this.address1 = address1;
        this.address2 = address2;
        this.tel = tel;
        this.gender = gender;
        this.userStatus = userStatus;
        this.typeId = typeId;
        this.productionAffiliation = productionAffiliation;
        this.productionName = productionName;
        this.occupationDetail = occupationDetail;
        this.weight = weight;
        this.hasMarriage = hasMarriage;
        this.hasChild = hasChild;
        this.experience = experience;
        this.averageResponseTime = averageResponseTime;
        this.averageEvaluation = averageEvaluation;
        this.appointments = appointments;
        this.organizerId = organizerId;
        this.agencyCode = agencyCode;
        this.isOpenProfile = isOpenProfile;
        this.genretags = genretags;
        this.hasLine = hasLine;
        this.protectorName = protectorName;
        this.protectorAddress = protectorAddress;
        this.protectorTel = protectorTel;
        this.protectorEmail = protectorEmail;
        this.created = created;
        this.lastLogin = lastLogin;
        this.twitterUrl = twitterUrl;
        this.twitterName = twitterName;
        this.instagramUrl = instagramUrl;
        this.instagramAccount = instagramAccount;
        this.catchCopy = catchCopy;
        this.castGenreIdList = castGenreIdList;
        this.wishWorkPrefectureId = wishWorkPrefectureId;
        this.tags = tags;
        this.lineAccessToken = lineAccessToken;
        this.youtubeChannelUrl = youtubeChannelUrl;
        this.youtubeChannelRegisteredCount = youtubeChannelRegisteredCount;
        this.tiktokUserId = tiktokUserId;
        this.tiktokFollowerCount = tiktokFollowerCount;     
        this.entryAbleProfileFlg = ProfileUtil.isEntryAbleProfile(
                                                                 name, 
                                                                 bmsImageHash1,
                                                                 myAppeal,
                                                                 experience,
                                                                 lastName, 
                                                                 firstName, 
                                                                 lastNameKana, 
                                                                 firstNameKana, 
                                                                 tel
                                                                 );
        this.extendWebsites = extendWebsites;
        this.country = country;
    }

    private static List<Long> getCastGenreList(List<CastGenreRelation> castGenreList) {
        List<Long> resultList = new ArrayList<Long>();
        for (CastGenreRelation entity : castGenreList) {
            resultList.add(entity.getGenreId());
        }
        return resultList;
    }

}