package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.v2.config.web.UserId;
import jp.cloudcasting.bijin.v2.model.dto.CheckJobCancelDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto;
import jp.cloudcasting.bijin.v2.service.CastPaymentService;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cast/api/")
@RequiredArgsConstructor
public class CastPaymentController {

    private final CastPaymentService castPaymentService;
    private final JobCancelService jobCancelService;

    @Operation(description = "CCI: MH-0036, MH-0037, MH-0076, MH-0077, MH-0078")
    @GetMapping("/payment-detail/{jobId}")
    public PaymentDetailDto getPaymentDetail(@PathVariable Long jobId, @UserId Long modelId) {
        return castPaymentService.getPaymentDetail(jobId, modelId, false);
    }

    @Operation(description = "CCI: MH-0085A")
    @GetMapping("/job/cancel/check/{jobId}")
    public CheckJobCancelDto checkJobCancel(@PathVariable Long jobId, @UserId Long modelId) {
        boolean isCancel = jobCancelService.checkJobCancel(jobId, modelId, null, false);
        CheckJobCancelDto result = new CheckJobCancelDto(isCancel, null);
        return result;
    }
}
