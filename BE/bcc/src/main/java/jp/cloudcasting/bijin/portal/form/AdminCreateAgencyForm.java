package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.portal.dto.AgencyDto;

import lombok.*;
import org.apache.commons.lang3.RandomStringUtils;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import jp.cloudcasting.bijin.portal.Constants;

/**
 * 代理店登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminCreateAgencyForm extends RecordForm<Agency, AgencyDto> {
	public AdminCreateAgencyForm() {
		super(Agency.class, AgencyDto.class);
	}
	
	@NotEmpty
	@Length(max = Constants.Agency.AGENCY_NAME_MAX_LENGTH)
	private String agencyName;
	
	@NotEmpty
	@Length(max = Constants.Agency.AGENCY_KANA_MAX_LENGTH)
	private String agencyKana;
	
	private String agencyCode = RandomStringUtils.randomAlphanumeric(4);
	
	private String password;
	
	private String email;

	private byte authorityLevel;
	
}
