package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.portal.dto.CastPaymentStatementMonthDetailPageDto;

public interface CastPaymentStatementMonthDetailPageRepository {
	CastPaymentStatementMonthDetailPageDto findPaymentMonthDetail(final Long id);

}
