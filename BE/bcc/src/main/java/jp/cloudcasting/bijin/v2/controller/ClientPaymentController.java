package jp.cloudcasting.bijin.v2.controller;

import io.swagger.v3.oas.annotations.Operation;

import java.util.Arrays;
import java.util.List;
import jp.cloudcasting.bijin.v2.config.web.UserId;
import jp.cloudcasting.bijin.v2.model.command.SaveJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.dto.CastMessageCancelDto;
import jp.cloudcasting.bijin.v2.model.dto.CheckJobCancelDto;
import jp.cloudcasting.bijin.v2.model.dto.ModelCancelDto;
import jp.cloudcasting.bijin.v2.model.dto.PaymentConfirmationDto;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client/api")
@RequiredArgsConstructor
public class ClientPaymentController {

    private final PaymentService paymentService;
    private final JobCancelService jobCancelService;

    @Operation(description = "CCI: MH-0033")
    @GetMapping("/settlement/detail/{encodedOrderId}")
    public PaymentConfirmationDto getPaymentConfirmation(@PathVariable String encodedOrderId) {
        return paymentService.getPaymentConfirmation(encodedOrderId);
    }

    @Operation(description = "CCI: MH-0053")
    @GetMapping("/job/cancel/{jobToken}")
    public List<ModelCancelDto> getModelCancelInJob(@PathVariable String jobToken, @UserId long clientId) {
        return jobCancelService.getModelCancelInJob(jobToken, clientId);
    }

    @Operation(description = "CCI: MH-0054")
    @PostMapping("/job/cancel")
    public void createJobCancel(@RequestBody SaveJobCancelCommand dto, @UserId long clientId) {
        dto.setClientId(clientId);
        jobCancelService.createJobCancel(dto);
    }

    @Operation(description = "CCI: MH-0085")
    @GetMapping("/job/cancel/check")
    public CheckJobCancelDto checkJobCancel(@RequestParam Long jobId, @RequestParam Long modelId) {
        boolean isCancel = jobCancelService.checkJobCancel(jobId, modelId, null, false);
        List<CastMessageCancelDto> castMessageCancel = jobCancelService.getCastMessageCancel(Arrays.asList(jobId), modelId);
        CheckJobCancelDto result = new CheckJobCancelDto(isCancel, castMessageCancel);
        return result;
    }
}
