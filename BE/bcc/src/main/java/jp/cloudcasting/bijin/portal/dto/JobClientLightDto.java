package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 事務局募集案件管理用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobClientLightDto {
	private JobLightDto job;
	private ClientLightDto client;
}
