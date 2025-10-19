package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.model.dto.ResultImportCsvDto;
import org.springframework.web.multipart.MultipartFile;

public interface AdminPaymentStatementV2Service {
    ResultImportCsvDto importPaymentStatementMonthData(MultipartFile csv);

    ResultImportCsvDto importPaymentStatementByPaymentId(MultipartFile csv);
}
