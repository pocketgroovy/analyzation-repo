package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;

import java.util.Date;

@Data
@ToString
public class EditReportForm {

    public Byte status;

    public Date operatedDatetime;

    public Byte evaluation;
}
