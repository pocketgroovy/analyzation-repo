package jp.cloudcasting.bijin.v2.client.bankcode.model;

import lombok.Data;

@Data
public class BcBranch {

    private String code;
    private String name;
    private String halfWidthKana;
    private String fullWidthKana;
    private String hiragana;
}
