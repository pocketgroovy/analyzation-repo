package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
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
@ToString
public class SubscriberSimpleForUploadedSubscriberImageDto {

	private Long id;
	private String email;
	private Long jobId;
	private Long clientUserId;

	public SubscriberSimpleForUploadedSubscriberImageDto(final long id, final String email, final long jobId, final long clientUserId) {
		this.id = id;
		this.email = new CryptoConverter().convertToEntityAttribute(email);
		this.jobId = jobId;
		this.clientUserId = clientUserId;
	}
}
