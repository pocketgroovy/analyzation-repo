package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.v2.config.web.UserId;
import jp.cloudcasting.bijin.v2.model.dto.BankAccountDto;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/enterprise/api")
@RequiredArgsConstructor
public class EnterpriseInvoiceApiController {

    private final InvoiceService invoiceService;

    @GetMapping("/organizer/bank-account")
    @Operation(description = "CCI: MH-0022, MH-0023")
    public BankAccountDto getOrganizerBankAccount(@UserId Long clientId) {
        return invoiceService.getOrganizerBankAccount(clientId);
    }
}
