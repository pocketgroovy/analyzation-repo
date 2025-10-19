package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.List;

import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;


/**
 * CAST_TOPページ_ジョブアラート DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobAlertDto {

    private Long id;
    private String jobName;
    private byte jobType;
    private String jobToken;
    private String mainImg;
    private Integer offerType;
    private String workPrefectureId;
    private Timestamp workStartDatetime;
    private Long subscriberId;
    private Long offerId;
    private String offerToken;

}
