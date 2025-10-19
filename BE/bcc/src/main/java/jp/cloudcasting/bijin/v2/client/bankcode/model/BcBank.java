package jp.cloudcasting.bijin.v2.client.bankcode.model;

import lombok.Data;

@Data
public class BcBank {

    private String code;
    private String name;
    private String halfWidthKana;
    private String fullWidthKana;
    private String hiragana;
    private String businessTypeCode;
    private String businessType;
}
