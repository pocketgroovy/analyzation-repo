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
public class ClientReportSearchDto {

    //決済ID
    private Long id;

    //決済案件ID
    //private JobDto job;

    private Long jobId;

    private Byte jobType;

    private String jobName;

    private String companyName;

    private byte clientTypeId;

    private Long clientId;

    //決済人数
    private Integer count;

    //決済に紐づくキャンセル報告数
    private Integer canselReportCount;

    //決済に紐づく報告数
    private Integer reportCount;

    //登録日時
    private Date registerDatetime;


}
