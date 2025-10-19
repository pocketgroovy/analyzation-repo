package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ModelProfileDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;
import java.util.Date;
import java.util.List;

/**
 * モデルプロフィール編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditModelProfileForm extends UserRecordForm<Model, ModelProfileDto> {
    public EditModelProfileForm() {
        super(Model.class, ModelProfileDto.class);
    }

    public EditModelProfileForm(Model src) {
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
        hasMarriage = src.getHasMarriage();
        hasChild = src.getHasChild();
        experience = src.getExperience();
        birthdate = src.getBirthdate();
        isOpenProfile =src.getIsOpenProfile();
        catchCopy = src.getCatchCopy();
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
    private Boolean hasMarriage;
    private Boolean hasChild;
    private String experience;
    private Date birthdate;

    private ProtectorForm subProfileForm;

    private Byte isOpenProfile;

    @Length(max = Constants.Model.CATCH_COPY_MAX_LENGTH,message = "キャッチコピーは{max}" + ApiErrors.BIG_LENGTH)
    private String catchCopy;

    private String instagramAccount;
    private Integer instagramFollowerCount;
    private String twitterName;
    private Integer twitterFollowerCount;
    private String blogUrl;
    private String youtubeUrl;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;

    private String wishWorkPrefectureId;

    private List<Long> castGenreIdList;

    private List<ExtendWebsite> extendWebsite;
}
