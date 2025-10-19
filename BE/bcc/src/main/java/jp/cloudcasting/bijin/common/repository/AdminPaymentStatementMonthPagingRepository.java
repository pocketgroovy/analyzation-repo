package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.portal.dto.admin.CastPaymentStatementMonthDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Payment テーブルリポジトリ
 */
public interface AdminPaymentStatementMonthPagingRepository {
	public Page<CastPaymentStatementMonthDto> findRecord(Pageable pageable, String profileCode, String sort, String order);
}
