package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.ModelLike;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import java.sql.Timestamp;

/**
 * お気に入りモデルDTO
 */
@Data
@AllArgsConstructor
@ToString
public class ModelLikeDto {
	private long id;
	private long clientId;
	private long modelId;
	private byte status;
	private Long updateUser;
	private Timestamp updDate;
	
	public ModelLikeDto(ModelLike modellike) {
		this(
				modellike.getId(),
				modellike.getClientId(),
				modellike.getModelId(),
				modellike.getStatus(),
				modellike.getUpdateUser(),
				modellike.getUpddate()
		);
	};
	
}
