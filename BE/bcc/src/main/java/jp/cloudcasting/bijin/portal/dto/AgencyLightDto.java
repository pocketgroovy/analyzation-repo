package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.Iterator;
import java.util.Set;

/**
 * 代理店 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class AgencyLightDto {

	private Long id;
    private Long userId;
    private String code;
    private String name;
    private int clientCount;
    private int activeCastCount;
    private int inActiveCastCount;
    private Timestamp created;
}