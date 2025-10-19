package jp.cloudcasting.bijin.portal.dto.enterprise;

import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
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
public class EnterpriseCastAgentManagementDto {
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
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private Byte prefectureId;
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
    List<GenretagDto> genretags;
    private boolean hasLine;
    private Timestamp created;
    private Timestamp lastLogin;
    private String catchCopy;
    private List<Long> castGenreIdList;
    private String wishWorkPrefectureId;
    private List<EnterpriseTagsDto> tags;
    private String lineAccessToken;
    private Byte isOpenProfile;
    private String instagramAccount;
    private String twitterName;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;
    private String country;

    private static List<Long> getCastGenreList(List<CastGenreRelation> castGenreList) {
        List<Long> resultList = new ArrayList<Long>();
        for (CastGenreRelation entity : castGenreList) {
            resultList.add(entity.getGenreId());
        }
        return resultList;
    }
}
