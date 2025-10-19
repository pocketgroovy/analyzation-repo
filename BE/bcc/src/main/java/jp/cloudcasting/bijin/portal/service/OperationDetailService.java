package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.OperationDetail;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.OperationDetailRepository;
import jp.cloudcasting.bijin.portal.dto.JobDateDTO;
import jp.cloudcasting.bijin.portal.dto.JobDateUpdateDTO;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OperationDetailService {
    @Autowired
    JobRepository jobRepository;
    @Autowired
    OperationDetailRepository operationDetailRepository;
    @Autowired
    ModelRepository modelRepository;
    private final InvoiceService invoiceService;

    public JobDateDTO getJobDate(Long jobId, Long castId) {
        Job job = jobRepository.findById(jobId).orElse(null);
        if (Objects.isNull(job)) {
            throw new BCCEntityNotFoundException("job not found. id : " + jobId);
        }

        checkCastExists(castId);

        OperationDetail operationDetail = operationDetailRepository.findByJobIdAndCastId(jobId, castId);
        boolean hasTaxCode = invoiceService.checkTaxCode(castId);

        if (Objects.isNull(operationDetail)) {
            return new JobDateDTO(
                    job.getWorkStartDatetime(),
                    job.getWorkEndDatetime(),
                    job.getWorkMeetingDatetime(),
                    null,
                    null,
                    null,
                    hasTaxCode
            );
        }
        return new JobDateDTO(
                job.getWorkStartDatetime(),
                job.getWorkEndDatetime(),
                job.getWorkMeetingDatetime(),
                operationDetail.getOperationStartDatetime(),
                operationDetail.getOperationEndDatetime(),
                operationDetail.getMeetingDatetime(),
                hasTaxCode
        );
    }

    public void updateJobDate(Long jobId, Long castId, JobDateUpdateDTO jobDateUpdateDTO) {
        checkJobExists(jobId);
        checkCastExists(castId);

        OperationDetail operationDetail = operationDetailRepository.findByJobIdAndCastId(jobId, castId);

        if (operationDetail == null) {
            operationDetail = new OperationDetail(null, jobId, castId, null, null, null);
            operationDetailRepository.save(operationDetail);
        }
        operationDetail.setOperationStartDatetime(jobDateUpdateDTO.getOperationStartDatetime());
        operationDetail.setOperationEndDatetime(jobDateUpdateDTO.getOperationEndDatetime());
        operationDetail.setMeetingDatetime(jobDateUpdateDTO.getMeetingDatetime());
        operationDetailRepository.save(operationDetail);

    }

    public void checkJobExists(Long jobId) {
        Job job = jobRepository.findById(jobId).orElse(null);
        if (Objects.isNull(job)) {
            throw new BCCEntityNotFoundException("job not found. id : " + jobId);
        }
    }

    public void checkCastExists(Long castId) {
        Model model = modelRepository.findById(castId).orElse(null);
        if (Objects.isNull(model)) {
            throw new BCCEntityNotFoundException("cast not found. id : " + castId);
        }
    }
}
