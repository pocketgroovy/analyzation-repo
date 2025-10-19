package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.CastGenre;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;

/**
 * キャストジャンル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class CastGenreDto {

	private long id;
	private String name;
	private Integer order;
	private byte status;
	private Timestamp created;
	private Timestamp updated;

	public CastGenreDto(CastGenre castGenre) {
		this(
				castGenre.getId(),
				castGenre.getName(),
				castGenre.getOrder(),
				castGenre.getStatus(),
				castGenre.getCreated(),
				castGenre.getUpdated()
		);
	}
}
