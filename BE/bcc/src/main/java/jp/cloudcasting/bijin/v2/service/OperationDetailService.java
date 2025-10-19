package jp.cloudcasting.bijin.v2.service;

import jp.cloudcasting.bijin.v2.entity.OperationDetailEntity;
import org.springframework.lang.Nullable;

public interface OperationDetailService {
    @Nullable
    OperationDetailEntity getOperationDetailByJobIdAndModelId(long jobId, long modelId);
}
