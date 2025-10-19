package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.portal.dto.agent.ClientJobDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

/**
 * service 案件ページングリポジトリ
 */
public interface JobPagingRepository extends PagingRepository<Job> {
	
	Page<Job> getPageStatus(byte status, List<String> sort, Sort.Direction direction, Pageable pageable);
	Page<JobDto> getJobPageByAgency(final User organizer,final Agency agency, final int pageNumber, final int pageSize, final Byte requestNum, final String sortColumn, String order, final String searchValue, final String searchColumn, final Byte jobType,List<Long> jobIds);
	Page<ClientJobDto> getClientJobPageByAgency(final Agency agency, final int pageNumber, final int pageSize, final Byte requestNum, final String sortColumn, String order, final String searchValue, final String searchColumn, final Byte jobType,List<Long> jobIds);
	
}
