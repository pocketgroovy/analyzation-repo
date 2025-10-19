package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import javax.validation.Valid;
import jp.cloudcasting.bijin.v2.config.web.UserId;
import jp.cloudcasting.bijin.v2.model.command.SaveBankAccountCommand;
import jp.cloudcasting.bijin.v2.model.command.SaveTaxCodeCommand;
import jp.cloudcasting.bijin.v2.model.dto.BankAccountDto;
import jp.cloudcasting.bijin.v2.model.dto.BankDto;
import jp.cloudcasting.bijin.v2.model.dto.BranchDto;
import jp.cloudcasting.bijin.v2.model.dto.CastInfoDto;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.dto.TaxDto;
import jp.cloudcasting.bijin.v2.model.query.GetTaxQuery;
import jp.cloudcasting.bijin.v2.model.query.SearchBankQuery;
import jp.cloudcasting.bijin.v2.model.query.SearchBranchQuery;
import jp.cloudcasting.bijin.v2.service.BankService;
import jp.cloudcasting.bijin.v2.service.BranchService;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import jp.cloudcasting.bijin.v2.service.TaxService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cast/api/")
@RequiredArgsConstructor
public class CastInvoiceApiController {

    private final BankService bankService;
    private final BranchService branchService;
    private final InvoiceService invoiceService;
    private final TaxService taxService;

    @Operation(description = "CCI: MH-0005, MH-0006, MH-0007, MH-0008, MH-0009")
    @GetMapping("/banks")
    public PageDto<BankDto> searchBanks(@Valid SearchBankQuery query) {
        return bankService.searchBankForCast(query);
    }

    @Operation(description = "CCI: MH-0010, MH-0011")
    @GetMapping("/branches")
    public PageDto<BranchDto> searchBranches(@Valid SearchBranchQuery query) {
        return branchService.searchBranch(query);
    }

    @Operation(description = "CCI: MH-0016")
    @GetMapping("/tax")
    public TaxDto getTax(@Valid GetTaxQuery query) {
        return taxService.getTax(query);
    }

    @GetMapping("/bank-account")
    @Operation(summary = "Get Bank Account Info for Cast", description = "CCI: MH-0002")
    public BankAccountDto getBankAccount(@UserId Long modelId) {
        return invoiceService.getBankAccount(modelId);
    }

    @PostMapping(value = "/bank-account")
    @Operation(summary = "Create Bank Account Info for Cast", description = "CCI: MH0015")
    public void saveBankAccount(@RequestBody @Valid SaveBankAccountCommand command, @UserId Long modelId) {
        invoiceService.saveBankAccount(modelId, command);
    }

    @PostMapping("/tax-code")
    @Operation(summary = "Save tax code for Cast", description = "CCI: MH0016")
    public void saveTaxCode(@Valid @RequestBody SaveTaxCodeCommand saveTaxCodeCommand, @UserId Long modelId) {
        invoiceService.saveTaxCode(modelId, saveTaxCodeCommand);
    }

    @GetMapping("/info")
    @Operation(summary = "Get Cast Info", description = "CCI: MH0002")
    public CastInfoDto getCastInfo(@UserId Long userId) {
        return invoiceService.getCastInfo(userId);
    }
}
