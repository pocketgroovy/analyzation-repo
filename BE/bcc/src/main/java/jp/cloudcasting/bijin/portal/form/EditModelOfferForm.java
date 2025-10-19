package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.OfferModel;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.OfferModelDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

/**
 * モデル用オファー編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class EditModelOfferForm extends OfferRecordForm<OfferModel, OfferModelDto> {
	public EditModelOfferForm() {
		super(OfferModel.class, OfferModelDto.class);
	}
	
	public EditModelOfferForm(OfferModel src) {
		this();
		super.setOfferValues(src.getOffer());

		imageUsageStart = src.getImageUsageStart();
		imageUsageEnd = src.getImageUsageEnd();
		snsUrl = src.getSnsUrl();
		snsHashtag = src.getSnsHashtag();
		transportationFee = src.getTransportationFee();
		appearanceFee = src.getAppearanceFee();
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
	
	private Date imageUsageStart;
	
	private Date imageUsageEnd;
	
	@Length(max = Constants.Offer.URL_LENGTH)
	private String snsUrl;
	
	@Length(max = Constants.Offer.HASHTAG_LENGTH)
	private String snsHashtag;
	
	private Integer transportationFee;
	
	private Integer appearanceFee;
	
}