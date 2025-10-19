package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Usergenretag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * モデル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class AllianceModelProfileLightDto {

	private long userId;
	private String profileCode;
	private String bmsImageHash1;
	private String catchCopy;
	private String name;

	public AllianceModelProfileLightDto(final Model model) {
		this(
			model.getUserId(),
			model.getProfileCode(),
			model.getBmsImageHash1(),
			model.getCatchCopy(),
			model.getUser().getName()
		);
	}
}
