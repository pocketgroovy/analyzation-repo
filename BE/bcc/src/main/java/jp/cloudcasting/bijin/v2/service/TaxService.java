package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.model.dto.TaxDto;
import jp.cloudcasting.bijin.v2.model.query.GetTaxQuery;

public interface TaxService {
    TaxDto getTax(GetTaxQuery query);

    void checkTaxCode(String taxCode);
}
