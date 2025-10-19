package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.User.Role;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.util.CsvReaderUtil;
import jp.cloudcasting.bijin.portal.util.CsvResponseEntityCreator;
import jp.cloudcasting.bijin.v2.model.command.AdminSaveBankAccountCommand;
import jp.cloudcasting.bijin.v2.model.dto.*;
import jp.cloudcasting.bijin.v2.model.dto.BankAccountCsvDto;
import jp.cloudcasting.bijin.v2.model.query.GetTaxQuery;
import jp.cloudcasting.bijin.v2.model.query.SearchBankQuery;
import jp.cloudcasting.bijin.v2.model.query.SearchBranchQuery;
import jp.cloudcasting.bijin.v2.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminInvoiceApiController {

    private final InvoiceService invoiceService;
    private final BankService bankService;
    private final BranchService branchService;
    private final TaxService taxService;
    private final HttpSession session;

    private static final String PROFILE_LIST = "PROFILELIST";

    @GetMapping("/bank-account/{modelId}")
    @Operation(description = "CCI: MH-0018")
    public BankAccountDto getBankAccount(@PathVariable Long modelId) {
        return invoiceService.getBankAccount(modelId);
    }

    @PostMapping("/bank-account/{modelId}")
    @Operation(description = "CCI: MH-0019")
    @Secured(Role.SUPER_ADMIN)
    public void saveBankAccount(@PathVariable Long modelId, @RequestBody @Valid AdminSaveBankAccountCommand command) {
        invoiceService.saveBankAccount(modelId, command);
    }

    @GetMapping("/organizer/bank-account/{clientId}")
    @Operation(description = "CCI: MH-0018")
    public BankAccountDto getOrganizerBankAccount(@PathVariable Long clientId) {
        return invoiceService.getOrganizerBankAccount(clientId);
    }

    @PostMapping("/organizer/bank-account/{clientId}")
    @Operation(description = "CCI: MH-0021")
    @Secured({ Role.SUPER_ADMIN, Role.MANAGE_ADMIN })
    public void saveOrganizerBankAccount(
        @PathVariable Long clientId,
        @RequestBody @Valid AdminSaveBankAccountCommand command
    ) {
        invoiceService.saveOrganizerBankAccount(clientId, command);
    }

    @Operation(description = "CCI: MH-0019")
    @GetMapping("/banks")
    public PageDto<AdminBankDto> searchBanks(@Valid SearchBankQuery query) {
        return bankService.searchAdminBank(query);
    }

    @Operation(description = "CCI: MH-0019")
    @GetMapping("/branches")
    public PageDto<AdminBranchDto> searchBranches(@Valid SearchBranchQuery query) {
        return branchService.searchAdminBranch(query);
    }

    @Operation(description = "CCI: MH-0016")
    @GetMapping("/tax")
    public TaxDto getTax(@Valid GetTaxQuery query) {
        return taxService.getTax(query);
    }

    /**
     * Get profileCodes in csv file
     * @param csv
     * @return
     */
    @RequestMapping(value = "/bankAccount/csv/profileCode", method = RequestMethod.POST)
    public boolean saveSessionProfileCodeFromCSV(@RequestPart("csv") MultipartFile csv) {
        try {
            final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
            if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
                List<String> profileList = CsvReaderUtil.getCsvDataWithIgnoreLine(csv, "＊");
                session.setAttribute(PROFILE_LIST, profileList);
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 口座情報CSV出力
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/bankAccount/csv", method = RequestMethod.GET)
    public ResponseEntity<?> bankAccountCSV(@ModelAttribute("auth") AuthUserDto auth) throws IOException {
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
            final List<List<Object>> rows = new ArrayList<>(BankAccountCsvDto.HEADERS);

            List<String> profileList = (List<String>) session.getAttribute(PROFILE_LIST);

            for (final BankAccountCsvDto bankAccount : invoiceService.findBankAccountCsvByProfileList(profileList)) {
                rows.add(bankAccount.toRow());
            }
            return CsvResponseEntityCreator.create("bankAccount", rows);
        } else {
            return null;
        }
    }
}
