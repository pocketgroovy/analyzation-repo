package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * Job カウント各種DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientSettlementCountDto {

    private int allCount;
    private int preOperationCount;
    private int evaluationBeforeCount;
    private int endCount;
}
