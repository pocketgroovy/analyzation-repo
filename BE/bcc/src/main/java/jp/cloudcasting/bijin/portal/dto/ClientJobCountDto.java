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
public class ClientJobCountDto {

    private int allCount;
    private int examinationCount;
    private int wantedCount;
    private int postExitCount;
    private int endCount;

}
