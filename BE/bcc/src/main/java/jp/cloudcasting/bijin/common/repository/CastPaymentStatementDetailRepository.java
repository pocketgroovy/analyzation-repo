package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.portal.dto.CastPaymentStatementDetailPageDto;

import java.util.Date;
import java.util.List;

public interface CastPaymentStatementDetailRepository {
	public List<CastPaymentStatementDetailPageDto> findPaymentDetailByProfileCodeAndPaymentMonth(String profileCode, Date paymentDate, Byte version);
}
