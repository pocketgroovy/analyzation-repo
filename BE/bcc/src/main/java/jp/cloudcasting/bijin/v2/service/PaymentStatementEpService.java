package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.model.dto.PaymentStatementEpDto;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.query.GetPaymentStatementByEpQuery;

public interface PaymentStatementEpService {
    PageDto<PaymentStatementEpDto> getPaymentStatementPage(GetPaymentStatementByEpQuery query, String agencyCode);
}
