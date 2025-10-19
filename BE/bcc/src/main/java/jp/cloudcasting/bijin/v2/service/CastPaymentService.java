package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto;
import org.springframework.lang.Nullable;

public interface CastPaymentService {
    @Nullable
    PaymentDetailDto getPaymentDetail(long jobId, long modelId, boolean isComplete);

    boolean checkCastHasReport(Long userId, String profileCode, Long jobId, Byte jobType);
}
