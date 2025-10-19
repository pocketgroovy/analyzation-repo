package jp.cloudcasting.bijin.common.repository;


import jp.cloudcasting.bijin.portal.dto.JobAlertDto;

import java.util.Collection;
import java.util.List;


public interface JobAlertRepository {

	public List<JobAlertDto> getJobAlertList(String profileCode, long receiverId);
}