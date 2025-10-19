package jp.cloudcasting.bijin.v2.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import jp.cloudcasting.bijin.v2.entity.JobCancelEntity;
import jp.cloudcasting.bijin.v2.model.command.AdminEditJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.command.AdminSaveJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.command.SaveJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.dto.*;
import jp.cloudcasting.bijin.v2.model.query.SearchJobCancelQuery;
import org.springframework.lang.Nullable;

public interface JobCancelService {
    void createJobCancel(SaveJobCancelCommand dto);

    PageDto<JobCancelDto> getJobCancelPage(SearchJobCancelQuery query);

    List<JobCancelLightDto> getJobCancelAll();

    void createJobCancel(AdminSaveJobCancelCommand command);

    void updateJobCancel(AdminEditJobCancelCommand command);

    JobCancelDetailDto getJobCancelDetail(Long cancelId);

    @Nullable
    List<ModelCancelDto> getModelCancelInJob(String jobToken, long clientId);

    void approveJobCancel(Long jobCancelId);

    void rejectJobCancel(Long jobCancelId);

    List<JobCancelResponseDto> findJobCancelByStatusAndOrderId(Byte status, Long orderId);

    List<CastPaymentCancelDto> getCancelByCast(List<JobCancelResponseDto> jobCancelResponseDtos);

    List<CastPaymentCancelDto> getCancelByClient(List<JobCancelResponseDto> jobCancelResponseDtos);

    boolean checkJobCancel(Long jobId, Long modelId, Byte type, Boolean isCheckReportComplete);

    JobDetailDto getJobDetailDto(Long jobId);

    List<CastMessageCancelDto> getCastMessageCancel(List<Long> jobIdList, Long modelId);

    List<CastMessageCancelDto> getCastMessageCancel(Map<Long, List<Long>> jobIdAndModelIdMap);

    String handleUpdatedAtCancel(Integer status, Byte type, LocalDateTime updatedAt, Byte ignoreType, Byte acceptType);

    List<JobCancelEntity> getByOrderIdAndApproved(Long orderId);

    int countCancelAllByCast(Long modelId, Long jobId);
}
