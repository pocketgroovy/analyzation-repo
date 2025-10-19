package jp.cloudcasting.bijin.portal.dto;


import jp.cloudcasting.bijin.common.entity.Job;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 事務局募集案件管理用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobClientDto {
	private JobDto job;
	private ClientDto client;

    public JobClientDto(Job job) {
    	this(new JobDto(job),new ClientDto(job.getClient()));
    }
}
