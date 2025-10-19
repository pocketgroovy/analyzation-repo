package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.OfferTalent;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.OfferTalentDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * タレント用オファー作成フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateTalentOfferForm extends RecordForm<OfferTalent, OfferTalentDto> {
	public CreateTalentOfferForm() {
		super(OfferTalent.class, OfferTalentDto.class);
	}
	
	@NotEmpty
	@Length(max = Constants.Offer.NAME_LENGTH)
	private String name;
	
	private long submitterId;
	
	@NotNull
	private long receiverId;
	
	@NotNull
	private byte genre;
	
	@Length(max = Constants.Offer.URL_LENGTH)
	private String url;
	
	@NotEmpty
	@Length(max = Constants.Offer.PLACE_LENGTH)
	private String workPlace;
	
	private boolean placeType;
	
	@Length(max = Constants.Offer.STATON_LENGTH)
	private String nearestStation;
	
	private Date workDay1;
	
	private Date workTime1;
	
	private Date workDay2;
	
	private Date workTime2;
	
	private Date workDay3;
	
	private Date workTime3;
	
	private boolean acceptsSuggestions;
	
	@Length(max = Constants.Offer.CONDITIONS_LENGTH)
	private String otherConditions;
	
	@Length(max = Constants.Offer.NOTES_LENGTH)
	private String notes;
	
	@Length(max = Constants.Offer.EVENT_TITLE_LENGTH)
	private String eventTitle;
	
	@Length(max = Constants.Offer.SPONSOR_LENGTH)
	private String sponsor;
	
	@Length(max = Constants.Offer.TARGET_LENGTH)
	private String target;
	
	private Byte capacity;
	
	private Integer budget;
	
	private String service;
	private String serviceUrl;
    private Byte createOption;
    private String talentSnsUrl;
    private String talentSnsHashtag;
    
	private Integer talentAppearanceFee;   
	
}