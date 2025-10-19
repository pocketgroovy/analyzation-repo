package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Report;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * Created by k-kato on 2017/03/29.
 */
@Data
@AllArgsConstructor
@ToString
public class ModelViolationReportDto {

    private ReportDto report;
    private String violationType;
    private String violationDetail;

    public ModelViolationReportDto(Report report){
        this(
                new ReportDto(report),
                report.getViolationType(),
                report.getViolationDetail()
        );
    }
}
