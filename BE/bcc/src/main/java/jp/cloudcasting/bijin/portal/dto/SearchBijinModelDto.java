package jp.cloudcasting.bijin.portal.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.cloudcasting.bijin.common.Constants.TimeZoneConstants;
import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.Usergenretag;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * モデル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class SearchBijinModelDto {
	private long userId;
	private String profileCode;
	private String bmsImageHash1;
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
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;
	private String blogUrl;
	private Long version;
	private String name;
	List<GenretagDto> genretags;

	private String talentToken;
	private long userByOrganizerId;
	private String image1;
	private String image2;
	private String image3;
	private String image4;
	private Byte genre;
	private String instagramAccount;
	private Byte reach;
	private String roots;
	private String twitterUrl;
	private String instagramUrl;
	private String profile;
	private byte typeId;
	private Integer price;

    private Integer averageResponseTime;
    private byte averageEvaluation;
    private int appointments;
    private String catchCopy;
	private String modelPrice;
	private String influencerPrice;
	private String talentPrice;
    private String twitterAccessToken;
    private String instagramAccessToken;
    private List<Long> castGenreIdList;
    private String twitterName;
	private Long organizerId;

	private ProductionLogoDto logo;
	private List<ExtendWebsite> extendWebsites;
	private String country;
	private Byte prefectureId;
	private String gender;

	public SearchBijinModelDto() {

	}

	public SearchBijinModelDto(ModelDto model, String twitterAccessToken,String instagramAccessToken,
			String youtubeChannelUrl, Integer youtubeChannelRegisteredCount, String tiktokUserId, Integer tiktokFollowerCount,
			ProductionLogoDto logo, String country) {

		 this.userId = model.getUserId();
		 this.profileCode = model.getProfileCode();
		 this.bmsImageHash1 = model.getBmsImageHash1();
		 this.occupation = model.getOccupation();
		 this.birthdate = model.getBirthdate();
		 this.currentPrefecturesId = model.getCurrentPrefecturesId();
		 this.height = model.getHeight();
		 this.bust = model.getBust();
		 this.waist = model.getWaist();
		 this.hip = model.getHip();
		 this.shoeSize = model.getShoeSize();
		 this.priority = model.getPriority();
		 this.specialSkill = model.getSpecialSkill();
		 this.hasModelExperience = model.getHasModelExperience();
		 this.hasActingExperience = model.getHasActingExperience();
		 this.performance = model.getPerformance();
		 this.myAppeal = model.getMyAppeal();
		 this.youtubeUrl = model.getYoutubeUrl();
		 this.facebookFriendCount = model.getFacebookFriendCount();
		 this.twitterFollowerCount = model.getTwitterFollowerCount();
		 this.instagramFollowerCount = model.getInstagramFollowerCount();
		 this.blogUrl = model.getBlogUrl();
		 this.version = model.getVersion();
		 this.name = model.getName();
		 this.genretags = model.getGenretags();
		 this.typeId = (byte)model.getTypeId();
		 this.averageResponseTime = model.getAverageResponseTime();
		 this.averageEvaluation = model.getAverageEvaluation();
		 this.appointments = model.getAppointments();
		 this.catchCopy = model.getCatchCopy();
		 this.modelPrice = model.getModelPrice();
		 this.influencerPrice = model.getInfluencerPrice();
		 this.talentPrice = model.getTalentPrice();
         this.twitterName = model.getTwitterName();
         this.instagramAccount = model.getInstagramName();
         this.organizerId = model.getOrganizerId();
		 this.twitterAccessToken = twitterAccessToken;
		 this.instagramAccessToken = instagramAccessToken;
		 this.castGenreIdList = getCastGenreList(model.getCastGenreList());
		 this.youtubeChannelUrl = youtubeChannelUrl;
		 this.youtubeChannelRegisteredCount = youtubeChannelRegisteredCount;
		 this.tiktokUserId = tiktokUserId;
		 this.tiktokFollowerCount = tiktokFollowerCount;
		 this.logo = logo;
		 this.country = country;
    }

	public SearchBijinModelDto(TalentDto talent, String twitterAccessToken,String instagramAccessToken,
			String youtubeChannelUrl, Integer youtubeChannelRegisteredCount, String tiktokUserId, Integer tiktokFollowerCount,
			ProductionLogoDto logo, List<ExtendWebsite> extendWebsites, String country) {

		this.userId = talent.getUserId();
		BigIntObfuscator.obfuscate(talent.getUserId());
		this.userByOrganizerId = talent.getUserByOrganizerId();
		this.bmsImageHash1 = talent.getBmsImageHash1();
		this.image2 = talent.getImage2();
		this.image3 = talent.getImage3();
		this.image4 = talent.getImage4();
		this.genre = talent.getGenre();
		this.instagramAccount = talent.getInstagramAccount();
		this.twitterFollowerCount = talent.getTwitterFollowerCount();
		this.instagramFollowerCount = talent.getInstagramFollowerCount();
		this.reach = talent.getReach();
		this.occupation = talent.getOccupation();
		this.birthdate = talent.getBirthdate();
		this.roots = talent.getRoots();
		this.blogUrl = talent.getBlogUrl();
		this.twitterUrl = talent.getTwitterUrl();
		this.instagramUrl = talent.getInstagramUrl();
		this.profile = talent.getProfile();
		this.version = talent.getVersion();
		this.name = talent.getName();
		this.typeId = talent.getTypeId();
		this.price = talent.getPrice();
		this.height = (short)((int)talent.getHeight());
		this.genretags = talent.getGenretags();
        this.averageResponseTime = talent.getAverageResponseTime();
        this.averageEvaluation = talent.getAverageEvaluation();
        this.appointments = talent.getAppointments();
        this.profileCode = talent.getProfileCode();
        this.twitterAccessToken = twitterAccessToken;
		this.instagramAccessToken = instagramAccessToken;
        this.currentPrefecturesId = talent.getCurrentPrefecturesId();
        this.catchCopy = talent.getCatchCopy();
        this.modelPrice = talent.getModelPrice();
        this.influencerPrice = talent.getInfluencerPrice();
        this.talentPrice = talent.getTalentPrice();
        this.twitterName = talent.getTwitterName();
        this.castGenreIdList = getCastGenreList(talent.getCastGenreList());
		this.youtubeChannelUrl = youtubeChannelUrl;
		this.youtubeChannelRegisteredCount = youtubeChannelRegisteredCount;
		this.tiktokUserId = tiktokUserId;
		this.tiktokFollowerCount = tiktokFollowerCount;
		this.logo = logo;
		this.extendWebsites = extendWebsites;
		this.country = country;
	}

	public SearchBijinModelDto(ModelDto model, String twitterAccessToken, String instagramAccessToken,
							   String youtubeChannelUrl, Integer youtubeChannelRegisteredCount, String tiktokUserId, Integer tiktokFollowerCount,
							   ProductionLogoDto logo, List<ExtendWebsite> extendWebsites, String country) {

		this.userId = model.getUserId();
		this.profileCode = model.getProfileCode();
		this.bmsImageHash1 = model.getBmsImageHash1();
		this.occupation = model.getOccupation();
		this.birthdate = model.getBirthdate();
		this.currentPrefecturesId = model.getCurrentPrefecturesId();
		this.prefectureId = model.getPrefectureId();
		this.gender = model.getGender();
		this.height = model.getHeight();
		this.bust = model.getBust();
		this.waist = model.getWaist();
		this.hip = model.getHip();
		this.shoeSize = model.getShoeSize();
		this.priority = model.getPriority();
		this.specialSkill = model.getSpecialSkill();
		this.hasModelExperience = model.getHasModelExperience();
		this.hasActingExperience = model.getHasActingExperience();
		this.performance = model.getPerformance();
		this.myAppeal = model.getMyAppeal();
		this.youtubeUrl = model.getYoutubeUrl();
		this.facebookFriendCount = model.getFacebookFriendCount();
		this.twitterFollowerCount = model.getTwitterFollowerCount();
		this.instagramFollowerCount = model.getInstagramFollowerCount();
		this.blogUrl = model.getBlogUrl();
		this.version = model.getVersion();
		this.name = model.getName();
		this.genretags = model.getGenretags();
		this.typeId = (byte)model.getTypeId();
		this.averageResponseTime = model.getAverageResponseTime();
		this.averageEvaluation = model.getAverageEvaluation();
		this.appointments = model.getAppointments();
		this.catchCopy = model.getCatchCopy();
		this.modelPrice = model.getModelPrice();
		this.influencerPrice = model.getInfluencerPrice();
		this.talentPrice = model.getTalentPrice();
		this.twitterName = model.getTwitterName();
		this.instagramAccount = model.getInstagramName();
		this.organizerId = model.getOrganizerId();
		this.twitterAccessToken = twitterAccessToken;
		this.instagramAccessToken = instagramAccessToken;
		this.castGenreIdList = getCastGenreList(model.getCastGenreList());
		this.youtubeChannelUrl = youtubeChannelUrl;
		this.youtubeChannelRegisteredCount = youtubeChannelRegisteredCount;
		this.tiktokUserId = tiktokUserId;
		this.tiktokFollowerCount = tiktokFollowerCount;
		this.logo = logo;
		this.extendWebsites = extendWebsites;
		this.country = country;
	}
	
	public static List<String> genretagList(List<Usergenretag> usergenretags, final Long userid) {
		ArrayList<String> castGenretags = new ArrayList<String>();
		for (Usergenretag usergenretag : usergenretags) {
			if (usergenretag.getUserid() == userid && usergenretag.getStatus() == (byte) 1
					&& usergenretag.getGenretag().getStatus() == (byte) 1) {
				castGenretags.add(usergenretag.getGenretag().getName());
			}
		}
		return castGenretags;
	}

	private static List<Long> getCastGenreList(List<CastGenreRelation> castGenreList) {
		List<Long> resultList = new ArrayList<Long>();
		for (CastGenreRelation entity : castGenreList) {
			resultList.add(entity.getGenreId());
		}
		return resultList;
	}

}