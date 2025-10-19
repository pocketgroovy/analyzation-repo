package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.OfferModel;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.OfferModelDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * モデルオファー作成フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateModelOfferForm extends RecordForm<OfferModel, OfferModelDto> {
	public CreateModelOfferForm() {
		super(OfferModel.class, OfferModelDto.class);
	}
	
	@NotEmpty
	@Length(max = Constants.Offer.NAME_LENGTH)
	private String name;
	
	@NotNull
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
	
	private Date imageUsageStart;
	
	private Date imageUsageEnd;
	
	@Length(max = Constants.Offer.URL_LENGTH)
	private String snsUrl;
	
	@Length(max = Constants.Offer.HASHTAG_LENGTH)
	private String snsHashtag;
	
	private Integer transportationFee;
	
	private Integer appearanceFee;
	
}
