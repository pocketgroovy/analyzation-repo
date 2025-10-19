package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.v2.config.web.UserId;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentStatementEpDto;
import jp.cloudcasting.bijin.v2.model.query.GetPaymentStatementByEpQuery;
import jp.cloudcasting.bijin.v2.service.PaymentStatementEpService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/enterprise/api")
@RequiredArgsConstructor
public class EnterprisePaymentStatementApiController {

    private final PaymentStatementEpService paymentStatementEpService;
    private final DatabaseService databaseService;

    @Operation(description = "CCI: MH-0048")
    @GetMapping("/payment-statement")
    public PageDto<PaymentStatementEpDto> getPaymentStatement(GetPaymentStatementByEpQuery query, @UserId Long userId) {
        return paymentStatementEpService.getPaymentStatementPage(query, databaseService.getAgencyCodeById(userId));
    }
}
