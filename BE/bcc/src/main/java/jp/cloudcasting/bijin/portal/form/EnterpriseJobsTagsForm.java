package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.NullAwareBeanUtilsBean;

import org.hibernate.validator.constraints.Length;

import org.springframework.data.jpa.repository.JpaRepository;

import lombok.Data;
import lombok.ToString;
import java.util.Date;
import java.lang.reflect.InvocationTargetException;

import javax.validation.constraints.Pattern;

@Data
@ToString
public class EnterpriseJobsTagsForm {

	private int id;
	private byte status;

}
