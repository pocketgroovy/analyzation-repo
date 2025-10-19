package jp.cloudcasting.bijin.portal.service.sns.post.insight;

import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import javax.servlet.http.HttpServletResponse;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.SnsPostInsight;
import jp.cloudcasting.bijin.common.entity.SnsPostReport;
import jp.cloudcasting.bijin.common.enums.SnsPost.Report;
import jp.cloudcasting.bijin.common.enums.sns.post.report.SnsPostReportStatus;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.sns.post.insight.SnsPostInsightRepository;
import jp.cloudcasting.bijin.common.repository.sns.post.report.SnsPostReportRepository;
import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.mapper.SnsPostInsightMapper;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.RegistrationSnsPostInsightForm;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.response.SnsPostInsightCsv;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.response.SnsPostInsightSearchResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.report.mapper.SnsPostReportMapper;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportAtFirstResponse;
import jp.cloudcasting.bijin.portal.service.message.SendMessageService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static jp.cloudcasting.bijin.portal.ButtonConstants.CONFIRMATION_BUTTON_CLICKED_MESSAGE;
import static jp.cloudcasting.bijin.portal.MessageConstants.REPORT_INSIGHT_RESENT_FROM_CAST_MESSAGE;
import static jp.cloudcasting.bijin.portal.MessageConstants.REPORT_INSIGHT_SENT_FROM_CAST_MESSAGE;
import static jp.cloudcasting.bijin.portal.URLConstants.DETAILED_CLIENT_JOB_INFO_SCREEN_4_URL;

@Service
@RequiredArgsConstructor
public class SnsPostInsightService {

    private final SnsPostInsightMapper snsPostInsightMapper;

    private final SnsPostReportMapper snsPostReportMapper;

    private final SnsPostInsightRepository snsPostInsightRepository;

    private final SnsPostReportRepository snsPostReportRepository;

    private final SendMessageService sendMessageService;

    private final JobRepository jobRepository;

    @Transactional
    public List<SnsPostReportAtFirstResponse> saveInsight(RegistrationSnsPostInsightForm registrationForm) {

        SnsPostReport report = snsPostReportRepository.findById(registrationForm.getReportId())
                .orElseThrow(() -> new BCCException("Could not find sns post report with id: " + registrationForm.getReportId()));

        if (report.getStatus().equals(SnsPostReportStatus.REGISTERED_NO_INSIGHT.getValue())) {
            report.setStatus(SnsPostReportStatus.REGISTERED_HAVE_INSIGHT.getValue());
            snsPostReportRepository.save(report);
        }

        SnsPostInsight insight;
        String message;
        if (snsPostInsightRepository.existsByReportId(registrationForm.getReportId())) {
            insight = snsPostInsightRepository.findByReportId(registrationForm.getReportId())
                    .orElseThrow(() -> new BCCException("Could not find sns post insight with report id: " + registrationForm.getReportId()));
            snsPostInsightMapper.mergeData(insight, registrationForm);
            message = REPORT_INSIGHT_RESENT_FROM_CAST_MESSAGE;
        } else {
            insight = snsPostInsightMapper.createInsight(registrationForm);
            message = REPORT_INSIGHT_SENT_FROM_CAST_MESSAGE;
        }

        snsPostInsightRepository.save(insight);

        List<SnsPostReport> reportList =
                snsPostReportRepository.findAllByJobIdAndModelId(
                        registrationForm.getJobId(),
                        registrationForm.getModelId());

        int index = 0;

        for( SnsPostReport postReport : reportList){
            if(Report.isSent(postReport.getStatus())){
                index++;
            }
            if(postReport.getId() == report.getId()){
                break;
            }
        }

        Job job = jobRepository.getOne(report.getJobId());
        String jobType = job.getJobType() == (byte) 0 ? "JB" : "OF" ;
        if (Objects.nonNull(job.getSnsCheckOptionBeforePosting()) && job.getSnsCheckOptionBeforePosting() == (byte) 1) {
            sendMessageService.sendMessageToClientFromAdmin(
                    report.getJobId(),
                    report.getModelId(),
                    String.format(DETAILED_CLIENT_JOB_INFO_SCREEN_4_URL, jobType + BigIntObfuscator.obfuscate(report.getJobId()), "&tabReport=true"),
                    String.format(message, index),
                    CONFIRMATION_BUTTON_CLICKED_MESSAGE);
        }

        return snsPostReportMapper.createReportListAtFirstResponse(reportList);
    }

    public Page<SnsPostInsightSearchResponse> getSnsPostInsightSearch(SnsPostSearchRequest request) {
        return snsPostInsightRepository.searchSnsPostInsight(request);
    }

    public void downloadSnsPostInsightCsvByJobId(HttpServletResponse response, String jobId) throws Exception {
        List<SnsPostInsightCsv> list = snsPostInsightRepository.downloadSnsPostInsightByJobId(jobId);
        downloadSnsInsightDraftCsv(response, list);
    }

    private void downloadSnsInsightDraftCsv(HttpServletResponse response, List<SnsPostInsightCsv> list) throws Exception {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), Charset.forName("Shift_JIS"))) {

            writer.write(
                    "オファーID,オファー名,社名,キャスト名,プロフィールコード,投稿内容,インサイト画像1,インサイト画像2,インサイト画像3,インサイト画像4,インサイト画像5,報告日時\n");
            for (SnsPostInsightCsv row : list) {
                String offerId =  Objects.isNull(row.getOfferId()) ? "" : row.getOfferId();
                String offerName = Objects.isNull(row.getOfferName()) ? "" : row.getOfferName();
                String clientName = row.getClientName();
                String castName = Objects.isNull(row.getCastName()) ? "" : row.getCastName();
                String profileCode = Objects.isNull(row.getProfileCode() ) ? "" : row.getProfileCode() ;
                String submittedAt = Objects.isNull(row.getSubmittedAt()) ? "" : row.getSubmittedAt().format(formatter);
                String postUrl = Objects.isNull(row.getPostUrl()) ? "" : row.getPostUrl();
                String img1 = Objects.isNull(row.getImg1() ) ? "" : row.getImg1();
                String img2 = Objects.isNull(row.getImg2()) ? "" : row.getImg2();
                String img3 = Objects.isNull(row.getImg3()) ? "" : row.getImg3();
                String img4 = Objects.isNull(row.getImg4()) ? "" : row.getImg4();
                String img5 = Objects.isNull(row.getImg5()) ? "" : row.getImg5();
                writer.write(offerId +
                        "," + offerName +
                        "," + clientName +
                        "," + castName +
                        "," + profileCode +
                        "," + postUrl +
                        "," + img1 +
                        "," + img2 +
                        "," + img3 +
                        "," + img4 +
                        "," + img5 +
                        "," + submittedAt + "\n");
            }
            writer.flush();
        }
    }

    public int countAllInsightForAdmin(){
       return snsPostInsightRepository.countAllByIdNotNull();
    }
}
