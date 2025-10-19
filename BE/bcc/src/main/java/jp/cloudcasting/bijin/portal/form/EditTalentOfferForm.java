package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.OfferTalent;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.OfferTalentDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

/**
 * タレント用オファー編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditTalentOfferForm extends OfferRecordForm<OfferTalent, OfferTalentDto> {
	public EditTalentOfferForm() {
		super(OfferTalent.class, OfferTalentDto.class);
	}
	
	public EditTalentOfferForm(OfferTalent src) {
		this();
		super.setOfferValues(src.getOffer());

		eventTitle = src.getEventTitle();
		sponsor = src.getSponsor();
		target = src.getTarget();
		capacity = src.getCapacity();
		budget = src.getBudget();
		service = src.getService();
		serviceUrl = src.getServiceUrl();
		createOption = src.getCreateOption();
		talentSnsUrl = src.getSnsUrl();
		talentSnsHashtag = src.getSnsHashtag();
		talentAppearanceFee = src.getTalentAppearanceFee();
		
	}
	
	@Length(max = Constants.Offer.NAME_LENGTH)
	private String name;
	
	private long version;
	
	private byte status;
	
	private byte genre;
	
	@Length(max = Constants.Offer.URL_LENGTH)
	private String url;
	
	@Length(max = Constants.Offer.PLACE_LENGTH)
	private String workPlace;
	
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