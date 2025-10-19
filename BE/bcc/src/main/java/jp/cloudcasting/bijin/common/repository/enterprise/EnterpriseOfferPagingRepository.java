package jp.cloudcasting.bijin.common.repository.enterprise;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.repository.PagingRepository;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import jp.cloudcasting.bijin.portal.dto.agent.ClientJobDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseOfferDto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

/**
 * service 案件ページングリポジトリ
 */
public interface EnterpriseOfferPagingRepository {
	
	Page<EnterpriseOfferDto> getEnterpriseJobPageByAgency(final String  agencyCode, final Pageable pageable, final String sortColumn, final String offerStatus);
}
