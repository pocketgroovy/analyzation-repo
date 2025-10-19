package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.TalentDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import java.sql.Date;

//import java.util.Date;

/**
 * タレント編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditTalentForm extends UserRecordForm<Model, TalentDto> {
	public EditTalentForm() {
		super(Model.class, TalentDto.class);
	}
	
	public EditTalentForm(Model src) {
		this();
		super.setUserValues(src.getUser());

		image1 = src.getBmsImageHash1();
		image2 = src.getImage2();
		image3 = src.getImage3();
		image4 = src.getImage4();
		genre = src.getGenre();
		instagramAccount = src.getInstagramAccount();
		twitterFollowerCount = src.getTwitterFollowerCount();
		instagramFollowerCount = src.getInstagramFollowerCount();
		reach = src.getReach();
		occupation = src.getOccupation();
		birthdate = src.getBirthdate();
		roots = src.getRoots();
		blogUrl = src.getBlogUrl();
		twitterUrl = src.getTwitterUrl();
		instagramUrl = src.getInstagramUrl();
		profile = src.getProfile();
		price = src.getPrice();
		height = Integer.valueOf(src.getHeight());
	}
	
	private String image1;
	private String image2;
	private String image3;
	private String image4;
	private Byte genre;
	private String instagramAccount;
	private Integer twitterFollowerCount;
	private Integer instagramFollowerCount;
	private Byte reach;
	private String occupation;
	private Date birthdate;

	private String password;

	@Length(max = Constants.User.ROOTS_MAX_LENGTH)
	private String roots;
	
	@Length(max = Constants.User.URL_LENGTH)
	private String blogUrl;
	
	@Length(max = Constants.User.URL_LENGTH)
	private String twitterUrl;
	
	@Length(max = Constants.User.URL_LENGTH)
	private String instagramUrl;
	
	@Length(max = Constants.User.PROFILE_DETAILS)
	private String profile;
	
	private Integer price;
	
	private Integer height;
	
}
