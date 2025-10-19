package jp.cloudcasting.bijin.common.repository.enterprise;

import java.util.List;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastCsvDto;

/**
 * Message テーブルリポジトリ
 */
public interface EnterpriseCastCsvRepository {
	public List<EnterpriseCastCsvDto> makeCastCsv(String agencyCode);
}
