package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.JobForMailDto;

public interface MailRepository {
    JobForMailDto getJobById(Long jobId);
}
