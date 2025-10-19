package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.repository.UserRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.NullAwareBeanUtilsBean;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.validation.constraints.Pattern;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;

@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public abstract class UserRecordForm<T, R> extends RecordForm<T, R> {
	public UserRecordForm(Class<T> entityClass, Class<R> dtoClass) {
		super(entityClass, dtoClass);
	}

	public R saveEntity(final T entity, final JpaRepository repository, final UserRepository userRepository, final Long accountId) {
		User user = entity == null ? new User() : userRepository.findById(id).orElse(null);

		try {
			new NullAwareBeanUtilsBean().copyProperties(user, this);
			userRepository.save(user);

			return super.saveEntity(entity, repository, accountId);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}

		return null;
	}

	protected void setUserValues(User src) {
		id = src.getId();
		name = src.getName();
		kana = src.getKana();
		password = src.getPassword();
		email = src.getEmail();
		typeId = src.getTypeId();
		lastLogin = src.getLastLogin();
		userStatus = src.getUserStatus();
		token = src.getToken();
		version = src.getVersion();
	}

	private long id;

	@Length(max = Constants.Client.CLIENT_NAME_MAX_LENGTH)
	private String name;

	@Length(max = Constants.Client.CLIENT_NAME_MAX_LENGTH)
	private String kana;

	@Pattern(regexp = Constants.Input.REGEXP_ALPHANUMERIC)
	@Length(max = Constants.User.PASS_MAX_LENGTH, min = Constants.User.PASS_MIN_LENGTH)
	private String password;

	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
	@Length(max = Constants.Client.EMAIL_MAX_LENGTH)
	private String email;

	private byte typeId;
	private byte userStatus;
	private String token;
	private long version;
	private Date lastLogin;
}
