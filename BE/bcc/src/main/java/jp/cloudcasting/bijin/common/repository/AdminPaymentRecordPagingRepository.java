package jp.cloudcasting.bijin.common.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import jp.cloudcasting.bijin.portal.dto.admin.AdminPaymentRecordDto;

/**
 * Payment テーブルリポジトリ
 */
public interface AdminPaymentRecordPagingRepository {
	public Page<AdminPaymentRecordDto> findRecord(Pageable pageable, String profileCode, String sort, String order);
}
