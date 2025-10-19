package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.ModelLight;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * モデル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ModelLightDto {

    private long userId;
    private String profileCode;
    private String name;
    private String bmsImageHash1;
    private String instagramAccount;

    public ModelLightDto(ModelLight model) {
		 this(
				 model.getUserId(),
				 model.getProfileCode(),
				 model.getName(),
				 model.getBmsImageHash1(),
				 model.getInstagramAccount()
		 );
    }
}