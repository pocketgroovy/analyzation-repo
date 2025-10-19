package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.v2.model.dto.ResultImportCsvDto;
import jp.cloudcasting.bijin.v2.service.AdminPaymentStatementV2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminPaymentStatementApiController {

    private final AdminPaymentStatementV2Service adminPaymentStatementV2Service;

    @PostMapping("/payment_statement_month/upload_csv_v2")
    @Secured(Constants.User.Role.SUPER_ADMIN)
    @Operation(description = "CCI: MH-0081")
    public ResultImportCsvDto uploadPaymentMonthCsvV2(@RequestPart("csv") MultipartFile csv) {
        return adminPaymentStatementV2Service.importPaymentStatementMonthData(csv);
    }

    @PostMapping("/payment_statement/upload_csv_v2")
    @Secured(Constants.User.Role.SUPER_ADMIN)
    @Operation(description = "CCI: MH-0081")
    public ResultImportCsvDto uploadPaymentCsvV2(@RequestPart("csv") MultipartFile csv) {
        return adminPaymentStatementV2Service.importPaymentStatementByPaymentId(csv);
    }
}
