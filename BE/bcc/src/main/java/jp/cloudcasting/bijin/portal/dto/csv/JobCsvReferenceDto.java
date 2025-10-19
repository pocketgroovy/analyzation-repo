package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.JobCsv;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;


/**
 * 案件CSV 参考報酬 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobCsvReferenceDto {
    private Long id;
    private Integer appearanceFee;

    public JobCsvReferenceDto(JobCsv job) {
        this(
                job.getId(),
                job.getAppearanceFee()!=null ? job.getAppearanceFee() : 0
        );
    }
}
