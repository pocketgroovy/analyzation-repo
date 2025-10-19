package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.util.NullAwareBeanUtilsBean;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.jpa.repository.JpaRepository;

import java.lang.reflect.InvocationTargetException;
import java.util.Date;

@Setter
@Getter
@ToString
@EqualsAndHashCode
public abstract class RecordForm<T, R> {
	private long registerAccountId;
	private Date registerDatetime;//TODO: フェードアウト
	private Date created;

	private final Class<T> entityClass;
	private final Class<R> dtoClass;

	protected RecordForm(Class<T> entityClass, Class<R> dtoClass) {
		this.entityClass = entityClass;
		this.dtoClass = dtoClass;
	}

	public R saveEntity(final JpaRepository repository, final Long accountId) {
		return saveEntity(null, repository, accountId);
	}

	public R saveEntity(final JpaRepository repository) {
		return saveEntity(null, repository, null);
	}

	public R saveEntity(final T entity, final JpaRepository repository) {
		return saveEntity(entity, repository, null);
	}

	public R saveEntity(T entity, final JpaRepository repository, final Long accountId) {
		try {
			if (entity == null) {

				setCreated(new Date());
				setRegisterDatetime(created);//TODO: フェードアウト

				entity = entityClass.newInstance();
			}

			if (accountId != null) {
				setRegisterAccountId(accountId);
			}

			new NullAwareBeanUtilsBean().copyProperties(entity, this);
			return dtoClass.getDeclaredConstructor(entityClass).newInstance(repository.saveAndFlush(entity));
		} catch (IllegalAccessException | InstantiationException | InvocationTargetException | NoSuchMethodException e) {
			e.printStackTrace();
		}

		return null;
	}
}
