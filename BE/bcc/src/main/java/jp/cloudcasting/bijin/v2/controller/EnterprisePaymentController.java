package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.v2.model.dto.CheckJobCancelDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/enterprise/api")
@RequiredArgsConstructor
public class EnterprisePaymentController {

    private final PaymentService paymentService;
    private final JobCancelService jobCancelService;

    @Operation(description = "CCI: MH-0045, MH-0046, MH-0079, MH-0080, MH-0083")
    @GetMapping("/payment-detail")
    public PaymentDetailDto getPaymentDetail(@RequestParam Long jobId, @RequestParam Long modelId) {
        return paymentService.getPaymentDetail(jobId, modelId);
    }

    @Operation(description = "CCI: MH-0085B")
    @GetMapping("/job/cancel/check")
    public CheckJobCancelDto checkJobCancel(@RequestParam Long jobId, @RequestParam Long modelId) {
        boolean isCancel = jobCancelService.checkJobCancel(jobId, modelId, null, false);
        CheckJobCancelDto result = new CheckJobCancelDto(isCancel, null);
        return result;
    }
}
