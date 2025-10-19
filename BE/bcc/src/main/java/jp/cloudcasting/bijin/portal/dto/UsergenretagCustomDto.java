package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.Date;

import jp.cloudcasting.bijin.common.entity.UsergenretagCustom;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * ユーザジャンルタグCustom DTO
 */
@Data
@AllArgsConstructor
@ToString
public class UsergenretagCustomDto {
	private String profileCode;
    private String aggregation;

    public UsergenretagCustomDto(UsergenretagCustom usergenretag) {
        this(
            usergenretag.getProfileCode(),
        	usergenretag.getAggregation()
        );
    }

}