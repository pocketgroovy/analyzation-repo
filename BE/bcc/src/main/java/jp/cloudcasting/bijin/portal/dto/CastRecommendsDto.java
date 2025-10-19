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
public class CastRecommendsDto {

    private long status;
    private long userId;
    private String userName;
    private String bmsImageHash1;
    private String productName;
    private String productImage;
    private int seenFlag;
    private String profileCode;

}