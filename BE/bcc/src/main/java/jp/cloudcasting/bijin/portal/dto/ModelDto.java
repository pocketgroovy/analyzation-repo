package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Usergenretag;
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
 * モデル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ModelDto {
    private long userId;
    private String profileCode;
    private String bmsImageHash1;
    private String image2;
    private String image3;
    private String image4;
    private String occupation;
    private String occupationDetail;
    private Date birthdate;
    private byte currentPrefecturesId;
    private Byte prefectureId;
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
    private String twitterUrl;
    private String instagramUrl;
    private Integer facebookFriendCount;
    private Integer twitterFollowerCount;
    private Integer instagramFollowerCount;
    private String blogUrl;
    private Long version;
    private String name;
    private String token;
    private Integer averageResponseTime;
    private byte averageEvaluation;
    private int appointments;
    private String firstName;
    private String lastName;
    private String firstNameKana;
    private String lastNameKana;
    private String email;
    private String tel;
    private String zip;
    private String gender;
    private Byte currentPrefectureId;
    private String address1;
    private String address2;
    private String agencyCode;
    private Timestamp created;

    private Boolean productionAffiliation;
    private String productionName;
    private String experience;
    private Short weight;
    private Boolean hasMarriage;
    private Boolean hasChild;
    private String line;
    private String twitter;
    private String facebook;
    private String instagram;
    private String twitterName;
    private String facebookName;
    private String instagramName;
    private byte isOpenProfile;
    private String organizerAgencyCode;
    private String protectorName;
    private String protectorAddress;
    private String protectorTel;
    private String protectorEmail;

    List<GenretagDto> genretags;
    private long typeId;

    private String catchCopy;
    private String modelPrice;
    private String influencerPrice;
    private String talentPrice;

    private List<CastGenreRelation> castGenreList;

    private Long organizerId;

    public ModelDto(Model model) {

             this(
            		 model.getUserId(),
            		 model.getProfileCode(),
            		 model.getBmsImageHash1(),
            		 model.getImage2(),
            		 model.getImage3(),
            		 model.getImage4(),
            		 model.getOccupation(),
                     model.getOccupationDetail(),
            		 model.getBirthdate(),
            		 model.getCurrentPrefecturesId(),
                     model.getPrefectureId(),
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
                     model.getTwitterUrl(),
                     model.getInstagramUrl(),
            		 model.getFacebookFriendCount(),
            		 model.getTwitterFollowerCount(),
            		 model.getInstagramFollowerCount(),
            		 model.getBlogUrl(),
            		 model.getUser().getVersion(),
            		 model.getUser().getName(),
            		 model.getUser().getToken(),
            		 model.getAverageResponseTime(),
                     model.getAverageEvaluation(),
                     model.getAppointments(),
                     model.getFirstName(),
                     model.getLastName(),
                     model.getFirstNameKana(),
                     model.getLastNameKana(),
                     model.getUser().getEmail(),
                     model.getTel(),
                     model.getZip(),
                     model.getGender(),
                     model.getCurrentPrefecturesId(),
                     model.getAddress1(),
                     model.getAddress2(),
                     model.getAgencyCode(),
                     model.getUser().getCreated(),
                     model.getProductionAffiliation(),
                     model.getProductionName(),
                     model.getExperience(),
                     model.getWeight(),
                     model.getHasMarriage(),
                     model.getHasChild(),
                     model.getSns() != null ? model.getSns().getLineAccessToken() : null,
                     model.getSns() != null ? model.getSns().getTwitterAccessToken() : null,
                     model.getSns() != null ? model.getSns().getFacebookAccessToken() : null,
                     model.getSns() != null ? model.getSns().getInstagramAccessToken() : null,
                     model.getSns() != null ? model.getSns().getTwitterAccountName() : null,
                     model.getSns() != null ? model.getSns().getFacebookAccountName() : null,
                     model.getInstagramAccount(),
                     model.getIsOpenProfile(),
                     model.getUserByOrganizerId() != null ? model.getUserByOrganizerId().getClients().iterator().next().getAgencyCode() : null,
                     model.getSubProfile() != null ? model.getSubProfile().getProtectorName() : null,
                     model.getSubProfile() != null ? model.getSubProfile().getProtectorAddress(): null,
                     model.getSubProfile() != null ? model.getSubProfile().getProtectorTel(): null,
                     model.getSubProfile() != null ? model.getSubProfile().getProtectorEmail(): null,
            		 model.getUser().getUsergenretags() == null ? Collections.emptyList() : model.getUser().getUsergenretags().stream().filter( usergenretag -> {
            				 return usergenretag.getUserid() == model.getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
            		 }
            		 ).map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList()),
//            			 genretagList(model.getUser().getUsergenretags(), model.getUserId())
            		 model.getUser().getTypeId(),
            		 model.getCatchCopy(),
                     model.getModelPrice(),
                     model.getInfluencerPrice(),
                     model.getTalentPrice(),
                     model.getCastGenreList(),
                     model.getOrganizerId()
             );
    }



	public static List<String> genretagList(List<Usergenretag> usergenretags, final Long userid) {
		ArrayList<String> castGenretags = new ArrayList<String>();
		for (Usergenretag usergenretag : usergenretags) {
			if (usergenretag.getUserid() == userid && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1) {
				castGenretags.add(usergenretag.getGenretag().getName());
			}
		}
		return castGenretags;
   }

}