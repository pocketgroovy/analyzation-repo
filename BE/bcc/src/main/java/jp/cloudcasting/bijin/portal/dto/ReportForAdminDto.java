package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;


/**
 * 完了報告 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ReportForAdminDto {

    private long id;
    private Long subscriberId;
    private Long offerId;
    private Byte status; // NULLが存在
    private String review;
    private Date operatedDatetime;
    private Byte evaluation;
    private byte reporterType;
    private long version;
    private Timestamp registerDatetime;
    private String violationType;
    private String violationDetail;

    // job
    private long jobId;
    private byte jobType;
    private String jobName;
    private long clientId;
    private String clientName;

    // cast
    private long castId;
    private String profileCode;
    private String castName;

    // client
    private byte clientTypeId;

    // CC Invoice
    private Boolean isStartCCInvoice;
}