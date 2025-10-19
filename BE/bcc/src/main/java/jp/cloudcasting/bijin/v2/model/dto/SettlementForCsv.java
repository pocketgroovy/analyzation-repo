package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Value;
import org.apache.commons.lang3.StringUtils;

@Value
public class SettlementForCsv {

    public static final SettlementForCsv EMPTY = new SettlementForCsv("", "");
    String taxCode;
    String productionName;

    public boolean emptyTaxCode() {
        return StringUtils.isEmpty(taxCode);
    }
}
