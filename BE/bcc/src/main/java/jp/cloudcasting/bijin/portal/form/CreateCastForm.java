package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.TalentDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;
import java.sql.Date;
import java.util.List;

/**
 * タレント登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateCastForm extends RecordForm<Model, TalentDto> {
	public CreateCastForm() {
		super(Model.class, TalentDto.class);
	}

	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String name;

	@Pattern(regexp = Constants.Input.REGEXP_ALPHANUMERIC)
    @Length(max = Constants.User.PASS_MAX_LENGTH, min = Constants.User.PASS_MIN_LENGTH)
	private String password;

	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
    @Length(max = Constants.User.EMAIL_MAX_LENGTH)
	private String email;

	private byte typeId;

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
	private String specialSkill;
	private Boolean hasModelExperience;
	private Boolean hasActingExperience;
	private String performance;
	private String myAppeal;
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
	private Boolean productionAffiliation;
	private String productionName;
	private String occupationDetail;
	private Short weight;
	private Boolean hasMarriage;
	private Boolean hasChild;
	private String experience;
	private Long organizerId;
	private String agencyCode;
    private String youtubeUrl;
    private String blogUrl;
    private String twitterUrl;
    private String instagramUrl;
    private int facebookFriendCount;
    private Integer instagramFollowerCount;
    private Integer twitterFollowerCount;
	private String instagramAccount;
	private String twitterName;
	private String catchCopy;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;

    private List<Long> castGenreList;
    private String wishWorkPrefectureId;
	private byte isOpenProfile;
	private List<ExtendWebsite> extendWebsites;
	private String country;

}
