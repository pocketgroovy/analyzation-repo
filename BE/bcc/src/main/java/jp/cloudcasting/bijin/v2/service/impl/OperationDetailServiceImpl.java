package jp.cloudcasting.bijin.v2.service.impl;

import jp.cloudcasting.bijin.v2.entity.OperationDetailEntity;
import jp.cloudcasting.bijin.v2.repository.OperationDetailRepository;
import jp.cloudcasting.bijin.v2.service.OperationDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OperationDetailServiceImpl implements OperationDetailService {

    private final OperationDetailRepository operationDetailRepository;

    @Override
    public OperationDetailEntity getOperationDetailByJobIdAndModelId(long jobId, long modelId) {
        return operationDetailRepository.findByJobIdAndCastId(jobId, modelId).orElse(null);
    }
}
