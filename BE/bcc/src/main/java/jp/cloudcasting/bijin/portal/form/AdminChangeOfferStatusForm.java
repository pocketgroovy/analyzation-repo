package jp.cloudcasting.bijin.portal.form;

import lombok.Data;

@Data
public class AdminChangeOfferStatusForm {
    private byte status;
    private Short passLevel;
    private String statusText;
    private Long jobId;
    private String genre;
    private String settlementCompleteAutoMessage;
    private Float serviceCastFee;
}
