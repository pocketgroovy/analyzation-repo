package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class JobDateDTO {
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Date workMeetingDatetime;
    private Date operationStartDatetime;
    private Date operationEndDatetime;
    private Date meetingDatetime;
    private boolean hasTaxCode;
}
