package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.JobsForModelDto;

import java.util.List;

/**
 * SearchCastRecommendJobsRepository created by suginohara
 */
public interface SearchCastRecommendJobsRepository {

	List<JobsForModelDto> getCastRecommendJobs(String profileCode, String agencyCode, List<Integer> offerTypeList, List<Integer> prefectureId, int listSize, Byte gender, Long Age, Long organizerId, Long userId);
}
