package jp.cloudcasting.bijin.v2.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import jp.cloudcasting.bijin.portal.Constants.User.Role;
import jp.cloudcasting.bijin.v2.model.command.AdminEditJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.command.AdminSaveJobCancelCommand;
import jp.cloudcasting.bijin.v2.model.dto.JobCancelDetailDto;
import jp.cloudcasting.bijin.v2.model.dto.JobCancelDto;
import jp.cloudcasting.bijin.v2.model.dto.JobCancelLightDto;
import jp.cloudcasting.bijin.v2.model.dto.JobDetailDto;
import jp.cloudcasting.bijin.v2.model.dto.PageDto;
import jp.cloudcasting.bijin.v2.model.query.SearchJobCancelQuery;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/api")
@RequiredArgsConstructor
public class AdminJobCancelApiController {

    private final JobCancelService jobCancelService;

    @GetMapping("/job-cancel/search")
    public PageDto<JobCancelDto> getJobCancelPage(SearchJobCancelQuery query) {
        return jobCancelService.getJobCancelPage(query);
    }

    @GetMapping("/job-cancel/all")
    public List<JobCancelLightDto> getJobCancelAll() {
        return jobCancelService.getJobCancelAll();
    }

    @Operation(description = "CCI: MH-0059")
    @PostMapping("/job-cancel")
    public void createJobCancel(@RequestBody AdminSaveJobCancelCommand query) {
        jobCancelService.createJobCancel(query);
    }

    @Operation(description = "CCI: MH-0058")
    @PutMapping("/job-cancel")
    public void updateJobCancel(@RequestBody AdminEditJobCancelCommand query) {
        jobCancelService.updateJobCancel(query);
    }

    @GetMapping("/job-cancel/{cancelId}")
    public JobCancelDetailDto getJobCancelDetail(@PathVariable Long cancelId) {
        return jobCancelService.getJobCancelDetail(cancelId);
    }

    @Operation(description = "CCI: MH-0057")
    @PutMapping("/job/cancel/approve/{jobCancelId}")
    @Secured(Role.SUPER_ADMIN)
    public void approveJobCancel(@PathVariable Long jobCancelId) {
        jobCancelService.approveJobCancel(jobCancelId);
    }

    @Operation(description = "CCI: MH-0057")
    @PutMapping("/job/cancel/reject/{jobCancelId}")
    @Secured(Role.SUPER_ADMIN)
    public void rejectJobCancel(@PathVariable Long jobCancelId) {
        jobCancelService.rejectJobCancel(jobCancelId);
    }

    @GetMapping("/job-cancel/job-detail/{jobId}")
    public JobDetailDto getJobDetail(@PathVariable Long jobId) {
        return jobCancelService.getJobDetailDto(jobId);
    }
}
