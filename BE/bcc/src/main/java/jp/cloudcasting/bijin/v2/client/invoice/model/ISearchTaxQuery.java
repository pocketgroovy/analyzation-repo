package jp.cloudcasting.bijin.v2.client.invoice.model;

import lombok.Data;

@Data
public class ISearchTaxQuery {

    // アプリケーションID / application ID
    private String id;

    private String number;

    private String type;

    private Integer history;
}
