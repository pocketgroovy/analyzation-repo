package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.entity.JobNotPublicByTag;
import jp.cloudcasting.bijin.common.repository.GenretagRepository;
import jp.cloudcasting.bijin.common.repository.JobNotPublicByTagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for class JobNotPublicByTag
 */
@Service
public class JobNotPublicByTagService {
    @Autowired
    JobNotPublicByTagRepository jobNotPublicByTagRepository;

    @Autowired
    GenretagRepository genretagRepository;

    /**
     * save all tagged jobs that are not displayed
     * @param jobId
     * @param tagNotPublicList the list of tags is not displayed
     */
    public void saveAllJobNotPublicByTag(Long jobId, Long[] tagNotPublicList) {

        if (tagNotPublicList == null) {
            return;
        }
        List<JobNotPublicByTag> jobNotPublicByTagList = new ArrayList<>();
        for (int i = 0; i < tagNotPublicList.length; i++) {
            Long tagId = tagNotPublicList[i];
            if (genretagRepository.existsById(tagId)) {
                jobNotPublicByTagList.add(new JobNotPublicByTag(jobId, tagId));
            }
        }
        jobNotPublicByTagRepository.saveAll(jobNotPublicByTagList);
    }

    /**
     * find tag by jobId
     * @param jobId
     * @return list of job tags
     */
    public Iterable<Integer> findTagsByJobId(Long jobId) {
        return jobNotPublicByTagRepository.findTagsByJobId(jobId);
    }

    /**
     * delete job not public by jobId
     * @param jobId
     */
    @Transactional
    public void deleteJobNotPublicByJobId(Long jobId) {
        jobNotPublicByTagRepository.deleteByJobId(jobId);
    }
}
