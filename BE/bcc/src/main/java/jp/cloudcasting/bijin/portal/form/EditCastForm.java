package jp.cloudcasting.bijin.portal.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.cloudcasting.bijin.common.Constants.TimeZoneConstants;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ModelProfileDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;
import java.util.Date;
import java.util.List;

/**
 * タレント登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditCastForm extends UserRecordForm<Model, ModelProfileDto> {
    public EditCastForm() {
        super(Model.class, ModelProfileDto.class);
    }

    public EditCastForm(Model src) {
        this();
        super.setUserValues(src.getUser());

        lastName = src.getLastName();
        firstName = src.getFirstName();
        lastNameKana = src.getLastNameKana();
        firstNameKana = src.getFirstNameKana();
        tel = src.getTel();
        zip = src.getZip();
        prefectureId = src.getPrefectureId();
        address1 = src.getAddress1();
        address2 = src.getAddress2();
        gender = src.getGender();
        height = src.getHeight();
        occupation = src.getOccupation();
        myAppeal = src.getMyAppeal();
        performance = src.getPerformance();
        productionAffiliation = src.getProductionAffiliation();
        currentPrefecturesId = src.getCurrentPrefecturesId();
        productionName = src.getProductionName();
        occupationDetail = src.getOccupationDetail();
        weight = src.getWeight();
        bmsImageHash1 = src.getBmsImageHash1();
        image2 = src.getImage2();
        image3 = src.getImage3();
        image4 = src.getImage4();
        hasMarriage = src.getHasMarriage();
        hasChild = src.getHasChild();
        experience = src.getExperience();
        birthdate = src.getBirthdate();
        youtubeUrl = src.getYoutubeUrl();
        blogUrl = src.getBlogUrl();
        twitterUrl = src.getTwitterUrl();
        instagramUrl = src.getInstagramUrl();
        facebookFriendCount = src.getFacebookFriendCount();
        instagramFollowerCount = src.getInstagramFollowerCount();
        twitterFollowerCount = src.getTwitterFollowerCount();
        instagramAccount = src.getInstagramAccount();
        catchCopy = src.getCatchCopy();
        wishWorkPrefectureId = src.getWishWorkPrefectureId();
        isOpenProfile = src.getIsOpenProfile();
    }

    @Length(max = Constants.Model.NAME_MAX_LENGTH,message = "姓は{max}" + ApiErrors.BIG_LENGTH)
    private String lastName;

    @Length(max = Constants.Model.NAME_MAX_LENGTH,message = "名は{max}" + ApiErrors.BIG_LENGTH)
    private String firstName;

    @Length(max = Constants.Model.NAME_MAX_LENGTH,message = "セイは{max}" + ApiErrors.BIG_LENGTH)
    private String lastNameKana;

    @Length(max = Constants.Model.NAME_MAX_LENGTH,message = "メイは{max}" + ApiErrors.BIG_LENGTH)
    private String firstNameKana;

    @Pattern(regexp = Constants.Input.REGEXP_ZIPNUMERIC)
    @Length(max = Constants.Model.ZIP_MAX_LENGTH,message = "郵便番号は{max}" + ApiErrors.BIG_LENGTH)
    private String zip;

    @Length(max = Constants.Model.ADDRESS_MAX_LENGTH,message = "住所は{max}" + ApiErrors.BIG_LENGTH)
    private String address1;

    @Length(max = Constants.Model.ADDRESS_MAX_LENGTH,message = "マンション名・部屋番号は{max}" + ApiErrors.BIG_LENGTH)
    private String address2;

    @Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
    @Length(max = Constants.Model.TEL_FAX_MAX_LENGTH,message = "電話番号は{max}" + ApiErrors.BIG_LENGTH)
    private String tel;

    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    @Length(max = Constants.Model.HEIGHT_MAX_LENGTH,message = "身長は{max}" + ApiErrors.BIG_LENGTH)
    private short height;

    private String occupation;

    @Length(max = Constants.Model.MYAPPEAL_MAX_LENGTH,message = "自己PRは{max}" + ApiErrors.BIG_LENGTH)
    private String myAppeal;

    private String gender;

    private String performance;

    private boolean productionAffiliation;

    private byte currentPrefecturesId;

    private byte prefectureId;

    private byte bust;
    private byte waist;
    private byte hip;
    private String shoeSize;
    private String productionName;
    private String occupationDetail;
    private Short weight;
    private String bmsImageHash1;
    private String image2;
    private String image3;
    private String image4;
    private Boolean hasMarriage;
    private Boolean hasChild;
    private String experience;
    @JsonFormat(pattern="yyyy-MM-dd", timezone = TimeZoneConstants.ASIA_TOKYO)
    private Date birthdate;
    private String youtubeUrl;
    private String blogUrl;
    private String twitterUrl;
    private String instagramUrl;
    private int facebookFriendCount;
    private Integer instagramFollowerCount;
    private Integer twitterFollowerCount;
    private String twitterName;
    private String instagramAccount;
    private String catchCopy;
    private String wishWorkPrefectureId;
    private byte isOpenProfile;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;
    
    List<Long> castGenreList;
    private String country;
}
