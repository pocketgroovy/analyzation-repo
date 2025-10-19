package jp.cloudcasting.bijin.v2.service.impl;

import jp.cloudcasting.bijin.v2.client.invoice.InvoiceClient;
import jp.cloudcasting.bijin.v2.client.invoice.model.ISearchResult;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import jp.cloudcasting.bijin.v2.model.dto.TaxDto;
import jp.cloudcasting.bijin.v2.model.query.GetTaxQuery;
import jp.cloudcasting.bijin.v2.service.TaxService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
public class TaxServiceImpl implements TaxService {

    private final InvoiceClient invoiceClient;

    @Override
    public TaxDto getTax(GetTaxQuery query) {
        TaxDto taxDto = new TaxDto();
        ISearchResult result = invoiceClient.getTax(query.getTaxCode());
        if (CollectionUtils.isEmpty(result.getAnnouncement())) {
            return taxDto;
        }
        taxDto.setOwnerName(result.getAnnouncement().get(0).getName());
        return taxDto;
    }

    @Override
    public void checkTaxCode(String taxCode) {
        ISearchResult result = invoiceClient.getTax(taxCode);
        if (CollectionUtils.isEmpty(result.getAnnouncement())) {
            throw ErrorCode.BAD_REQUEST.asException("invalid taxtCode : " + taxCode);
        }
    }
}
