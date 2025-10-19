package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.SkillGenre;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;

/**
 * スキル設定ジャンル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class SkillGenreDto {

	private long id;
	private String name;
	private Integer sort;

	public SkillGenreDto(SkillGenre skillGenre) {
		this(
				skillGenre.getId(),
				skillGenre.getName(),
				skillGenre.getSort()
		);
	}
}
