package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.helper.DateHelper;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.thymeleaf.util.ListUtils;

import java.util.*;

/**
 * 案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobMessageDto {

    private long id;
    private String jobToken;
    private String token;
    private String jobName;
    private byte jobType;
    private long clientId;
    private Integer appearanceFee;

}
