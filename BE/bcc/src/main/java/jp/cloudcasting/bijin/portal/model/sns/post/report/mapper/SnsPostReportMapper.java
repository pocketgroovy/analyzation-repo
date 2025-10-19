package jp.cloudcasting.bijin.portal.model.sns.post.report.mapper;

import jp.cloudcasting.bijin.common.entity.SnsPostInsight;
import jp.cloudcasting.bijin.common.entity.SnsPostReport;
import jp.cloudcasting.bijin.common.enums.sns.post.report.SnsPostReportStatus;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.model.sns.post.report.request.RegistrationSnsPostReportForm;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportAtFirstResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportDetailResponse;
import jp.cloudcasting.bijin.portal.service.FileService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

@Component
public class SnsPostReportMapper {

    @Autowired
    FileService fileService;

    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    @Autowired
    SnsPostService snsPostService;


    public SnsPostReport createReportAtFirst(Long jobId, Long modelId) {
        return SnsPostReport.builder()
                .jobId(jobId)
                .modelId(modelId)
                .status(SnsPostReportStatus.UNREGISTERED.getValue())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public List<SnsPostReportAtFirstResponse> createReportListAtFirstResponse(List<SnsPostReport> reportList) {

        List<SnsPostReportAtFirstResponse> responses = new ArrayList<>();

        for (int i = 0; i < reportList.size(); i++) {
            SnsPostReportAtFirstResponse response = SnsPostReportAtFirstResponse.builder()
                    .snsPostReportId(reportList.get(i).getId())
                    .jobId(reportList.get(i).getJobId())
                    .modelId(reportList.get(i).getModelId())
                    .name(this.makeReportName(i))
                    .status(reportList.get(i).getStatus())
                    .build();

            responses.add(response);
        }

        return responses;
    }

    public void mergeData(SnsPostReport report, RegistrationSnsPostReportForm registrationForm) {

        report.setStatus(SnsPostReportStatus.REGISTERED_NO_INSIGHT.getValue());
        report.setPostUrl(registrationForm.getPostUrl());
        report.setSubmittedAt(LocalDateTime.now());

        if (Objects.isNull(registrationForm.getImageReport())) {
            report.setImg(null);
        } else {
            long timestamp = new Date().getTime();
            String imageExtension = fileService.getFileExtension(registrationForm.getImageReport());
            String imageName = "imgReport" + timestamp + "." + imageExtension;
            report.setImg(imageName);
            fileService.uploadFileToS3(awsBucketName, registrationForm.getImageReport(), "postreport/"+ report.getId() + "/" + imageName);
        }
    }

    public SnsPostReportDetailResponse createReportDetailResponse(Long reportId,
                                                                 List<SnsPostReport> reportList,
                                                                 SnsPostInsight insight) {

        SnsPostReport snsPostReport = reportList.stream()
                .filter(report -> report.getId().equals(reportId))
                .findFirst()
                .orElseThrow(() -> new BCCException("Could not find sns post draft with id: " + reportId));

        int reportIndex = IntStream.range(0,  reportList.size())
                .filter(i -> reportList.get(i).getId().equals(reportId))
                .findFirst()
                .orElseThrow(() -> new BCCException("Could not find sns post draft with id: " + reportId));

        List<String> imageInsightListResponse = new ArrayList<>();
        if (Objects.isNull(insight)) {
            imageInsightListResponse = Collections.emptyList();
        } else {
            List<String> imageList = new ArrayList<>();
            imageList.add(insight.getImg1());
            imageList.add(insight.getImg2());
            imageList.add(insight.getImg3());
            imageList.add(insight.getImg4());
            imageList.add(insight.getImg5());

            for (String s : imageList) {
                if (StringUtils.isBlank(s)) {
                    break;
                }
                imageInsightListResponse.add(s);
            }
        }

        SnsPostReportDetailResponse response = SnsPostReportDetailResponse.builder()
                .snsPostReportId(snsPostReport.getId())
                .snsPostInsightId(Objects.isNull(insight) ? null : insight.getId())
                .name(this.makeReportName(reportIndex))
                .jobId(snsPostReport.getJobId())
                .modelId(snsPostReport.getModelId())
                .status(snsPostReport.getStatus())
                .postUrl(snsPostReport.getPostUrl())
                .imageReportName(snsPostReport.getImg())
                .imageInsightList(imageInsightListResponse)
                .build();

        return response;
    }

    private String makeReportName(int index) {
        return snsPostService.getNumberFullWidth(index) + "投稿目";
    }
}
