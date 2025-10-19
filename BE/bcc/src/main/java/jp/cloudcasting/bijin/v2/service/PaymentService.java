package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.model.dto.PaymentConfirmationDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto;

import java.util.Date;

public interface PaymentService {
    PaymentConfirmationDto getPaymentConfirmation(String encodedOrderId);

    PaymentDetailDto getPaymentDetail(long jobId, long modelId);

    float getConsumptionTax(Date transactionDatetime);
}
