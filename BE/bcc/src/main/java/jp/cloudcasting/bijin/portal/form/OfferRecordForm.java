package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.NullAwareBeanUtilsBean;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.springframework.data.jpa.repository.JpaRepository;

import java.lang.reflect.InvocationTargetException;
import java.util.Date;

@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public abstract class OfferRecordForm<T, R> extends RecordForm<T, R> {
	public OfferRecordForm(Class<T> entityClass, Class<R> dtoClass) {
		super(entityClass, dtoClass);
	}

	public R saveEntity(final T entity, final JpaRepository repository, final OfferRepository offerRepository, final Long accountId) {
		Offer offer = entity == null ? new Offer() : offerRepository.findById(id).orElse(null);

		try {
			new NullAwareBeanUtilsBean().copyProperties(offer, this);
			offerRepository.save(offer);

			return super.saveEntity(entity, repository, accountId);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}

		return null;
	}

	protected void setOfferValues(Offer src) {
		id = src.getId();
		name = src.getName();
		status = src.getStatus();
		statusText = src.getStatusText();
		genre = src.getGenre();
		workPlace = src.getWorkPlace();
		nearestStation = src.getNearestStation();
		workDay1 = src.getWorkDay1();
		workTime1 = src.getWorkTime1();
		workDay1 = src.getWorkDay2();
		workTime2 = src.getWorkTime2();
		workDay1 = src.getWorkDay3();
		workTime3 = src.getWorkTime3();
		acceptsSuggestions = src.getAcceptsSuggestions();
		otherConditions = src.getOtherConditions();
		notes = src.getNotes();
	}

	private Long id;
	
	@Length(max = Constants.Offer.NAME_LENGTH)
	private String name;
	
	private byte status;
	
	private String statusText;

	private byte genre;
	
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
}