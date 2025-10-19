package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.v2.model.dto.PaymentConfirmationDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto;
import jp.cloudcasting.bijin.v2.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final PaymentService paymentService;

    @Operation(description = "CCI: MH-0039")
    @GetMapping("/payment-detail")
    public PaymentDetailDto getPaymentDetail(@RequestParam Long jobId, @RequestParam Long modelId) {
        return paymentService.getPaymentDetail(jobId, modelId);
    }

    @Operation(description = "CCI: MH-0035")
    @GetMapping("/settlement/detail/{encodedOrderId}")
    public PaymentConfirmationDto getPaymentConfirmation(@PathVariable String encodedOrderId) {
        return paymentService.getPaymentConfirmation(encodedOrderId);
    }
}
