package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.portal.dto.CastJobListNewDto;
import jp.cloudcasting.bijin.portal.dto.ClientJobListDto;
import jp.cloudcasting.bijin.portal.dto.JobClientLightDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseClientJobListDto;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Created by k-kato on 2017/02/10.
 */
public interface JobSearchPagingRepository {

    Page<CastJobListNewDto> searchApplicantsJob(
            String profileCode,
            String agencyCode,
            List<Integer> offerTypeList,
            List<Integer> prefectureId,
            Long userId,
            boolean isAuditionOnly,
            String sortColumn,
            Pageable pageable,
            Long organizerId,
            boolean hasTaxCode,
            int castFeeRatio,
            boolean inProduction);

    int numJobsByRegion(String profileCode, Long userId, List<Integer> prefectureId);

    Page<JobClientLightDto> getAdminJobsLightPage(String sortColumn, String order, Byte requestNum, Pageable pageable,
                                                      String clientName, String kanaClientName, String agentCode, String jobName, String jobId, String clientTypeId);

	Page<ClientJobListDto> getClientJobsPage(String sortColumn, String order, Byte requestNum, PageRequest pageable,
			Long clientId, Byte jobType, String searchValue, Byte searchType);

    Page<ClientJobListDto> getClientJobsPastOfferPage(PageRequest pageable, Long clientId, Byte searchColumn, String searchValue);
    
    Page<EnterpriseClientJobListDto> getEnterpriseClientJobsPage(String sortColumn, String order, Byte requestNum, PageRequest pageable,
            Long clientId, Byte jobType, String searchValue, Byte searchType);

    Job getJobById(Long jobId);

}
