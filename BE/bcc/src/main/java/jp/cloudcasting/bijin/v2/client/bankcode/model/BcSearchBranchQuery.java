package jp.cloudcasting.bijin.v2.client.bankcode.model;

import lombok.Data;

@Data
public class BcSearchBranchQuery {

    // https://api.docs.bankcode-jp.com/#filter-grammar
    private String filter;

    private String sort;

    private Integer limit;

    private String cursor;
}
