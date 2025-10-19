package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.dto.ReportDto;
import lombok.*;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.Date;

/**
 * 案件登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateReportForm extends RecordForm<Report, ReportDto> {
    public CreateReportForm() {
        super(Report.class, ReportDto.class);
    }

    private Offer offer;

    private Subscriber subscriber;

    @NotEmpty
    private String review;

    private Date operatedDatetime;

    //@NotNull
    private byte evaluation;

    //subscrierIdを確認用
    private String jobId;
    
    private byte reporterType = 2;

    private Long modelId;
}
