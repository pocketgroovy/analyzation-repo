package jp.cloudcasting.bijin.common.repository;

import jp.cloudcasting.bijin.portal.dto.csv.PaymentCsvDto;

import java.util.List;


public interface PaymentCsvDtoRepository{

    List<PaymentCsvDto> getPaymentCsvList(Byte periodColumn, int periodStartDate, int periodEndDate, int startPosition);

    Integer numPaymentCsv(Byte periodColumn, int periodStartDate, int periodEndDate, int startPosition);
}