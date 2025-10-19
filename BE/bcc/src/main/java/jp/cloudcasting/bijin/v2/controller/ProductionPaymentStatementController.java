package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.common.entity.ProdPaymentStatementMonthAddName;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.admin.OrganizerPaymentStatementMonthDto;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.v2.model.dto.ResultImportCsvDto;
import jp.cloudcasting.bijin.v2.service.ProductionPaymentStatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class ProductionPaymentStatementController {

    private final ProductionPaymentStatementService productionPaymentStatementService;

    private final DatabaseService databaseService;

    @Operation(description = "CCI: MH-0047")
    @Secured(Constants.User.Role.SUPER_ADMIN)
    @GetMapping("/production/payment-statement/{pageNumber}/{pageSize}")
    public Page<OrganizerPaymentStatementMonthDto> getPaymentDetail(
            @PathVariable int pageNumber
            , @PathVariable int pageSize
            , @RequestParam String keyword
            , @RequestParam boolean searchName
            , @RequestParam boolean searchAgencyCode
            , @RequestParam Optional<String> sort
            , @RequestParam Optional<String> order
            , @ModelAttribute("auth") AuthUserDto auth) {
        // role check
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(Constants.RegexConstants.SELECT_ALL + Constants.User.Role.MANAGE_ADMIN + Constants.RegexConstants.SELECT_ALL)) {
            return databaseService.getOrganizationPaymentStatementMonthPage(pageNumber, pageSize, keyword, searchName, searchAgencyCode, sort.orElse(null), order.orElse(null));
        }
        return null;

    }

    @PostMapping("/production/payment-statement/upload_csv_month")
    @Secured(Constants.User.Role.SUPER_ADMIN)
    @Operation(description = "CCI: MH-0047")
    public ResultImportCsvDto uploadPaymentMonthCsvMonth(@RequestPart("csv") MultipartFile csv) throws ExecutionException, InterruptedException, IOException {
        return productionPaymentStatementService.importPaymentStatementData(csv);
    }

    @PostMapping("/production/payment-statement/upload_csv_id")
    @Secured(Constants.User.Role.SUPER_ADMIN)
    @Operation(description = "CCI: MH-0047")
    public ResultImportCsvDto uploadPaymentMonthCsvId(@RequestPart("csv") MultipartFile csv) throws ExecutionException, InterruptedException, IOException {
        return productionPaymentStatementService.importPaymentStatementDetailData(csv);
    }

    @Operation(description = "CCI: MH-0047")
    @Secured(Constants.User.Role.SUPER_ADMIN)
    @DeleteMapping("/production/payment-statement/{prodId}")
    public void deleteProdPaymentStatement(@PathVariable long prodId, @ModelAttribute("auth") AuthUserDto auth) {
        productionPaymentStatementService.delete(prodId);
    }

}
