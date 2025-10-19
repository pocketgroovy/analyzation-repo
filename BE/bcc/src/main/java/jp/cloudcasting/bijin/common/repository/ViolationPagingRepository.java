package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.common.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

/**
 * Message テーブルリポジトリ
 */
public interface ViolationPagingRepository extends PagingRepository<Report>  {
	
	public Page<Report> findViolantion(final boolean violationDetail, final boolean castName, 
			final boolean profileCode, final boolean jobToken, final String searchValue, 
			final String sortColumn, final String sortOrder, final PageRequest pageRequest);
	
	public List<Report> getAllViolationList();
}
