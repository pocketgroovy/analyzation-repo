package jp.cloudcasting.bijin.portal.service.sns.post.report;

import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.SnsPostInsight;
import jp.cloudcasting.bijin.common.entity.SnsPostReport;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.repository.ClientRepository;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.sns.post.insight.SnsPostInsightRepository;
import jp.cloudcasting.bijin.common.repository.sns.post.report.SnsPostReportRepository;
import jp.cloudcasting.bijin.common.service.RoleService;
import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.report.mapper.SnsPostReportMapper;
import jp.cloudcasting.bijin.portal.model.sns.post.report.request.RegistrationSnsPostReportForm;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportAtFirstResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportCsv;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportDetailResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportSearchResponse;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.service.message.SendMessageService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jp.cloudcasting.bijin.common.enums.SnsPost.Report;

import jp.cloudcasting.bijin.portal.Constants.User.Role;

import static jp.cloudcasting.bijin.portal.ButtonConstants.CONFIRMATION_BUTTON_CLICKED_MESSAGE;
import static jp.cloudcasting.bijin.portal.MessageConstants.REPORT_RESENT_FROM_CAST_MESSAGE;
import static jp.cloudcasting.bijin.portal.MessageConstants.REPORT_SENT_FROM_CAST_MESSAGE;
import static jp.cloudcasting.bijin.portal.URLConstants.DETAILED_CLIENT_JOB_INFO_SCREEN_4_URL;

@Service
@RequiredArgsConstructor
public class SnsPostReportService {

    private final SnsPostReportRepository snsPostReportRepository;

    private final SnsPostInsightRepository snsPostInsightRepository;

    private final ClientRepository clientRepository;

    private final MailerService mailerService;

    private final MailMessageService mailMessageService;

    private final SnsPostReportMapper snsPostReportMapper;

    private final RoleService roleService;

    private final SendMessageService sendMessageService;

    private final SnsPostService snsPostService;

    private final JobRepository jobRepository;

    public List<SnsPostReportAtFirstResponse> saveAndGetAllAtFirst(Long jobId, Long modelId) {

        SnsPostReport snsPostReport = snsPostReportMapper.createReportAtFirst(jobId, modelId);

        snsPostReportRepository.save(snsPostReport);

        List<SnsPostReport> reportList = snsPostReportRepository.findAllByJobIdAndModelId(jobId, modelId);

        return snsPostReportMapper.createReportListAtFirstResponse(reportList);
    }

    public List<SnsPostReportAtFirstResponse> findAllAtFirst(Long jobId, Long modelId, HttpServletRequest request, boolean isGetAll) {

        boolean isView = roleService.handleRole(request, Role.MODEL) || (roleService.handleRole(request, Role.ORGANIZER) && isGetAll);
        List<SnsPostReport> reportList = isView
                ? snsPostReportRepository.findAllByJobIdAndModelId(jobId, modelId)
                : snsPostReportRepository.findAllByJobIdAndModelIdAndStatusNot(jobId, modelId, 0);

        return snsPostReportMapper.createReportListAtFirstResponse(reportList);
    }

    @Transactional
    public List<SnsPostReportAtFirstResponse> registerReport(RegistrationSnsPostReportForm registrationForm)
            throws MessagingException {

        SnsPostReport report = this.findById(registrationForm.getSnsPostReportId());

        String message = Objects.isNull(report.getStatus()) || !Report.isSent(report.getStatus())
                ? REPORT_SENT_FROM_CAST_MESSAGE  : REPORT_RESENT_FROM_CAST_MESSAGE;



        snsPostReportMapper.mergeData(report, registrationForm);

        snsPostReportRepository.save(report);

        List<SnsPostReport> reportList =
                snsPostReportRepository.findAllByJobIdAndModelId(
                        report.getJobId(),
                        report.getModelId());

        int index = 0;

        for( SnsPostReport postReport : reportList){
            if(postReport.getId() == report.getId()){
                break;
            }

            if(Report.isSent(postReport.getStatus())){
                index++;
            }
        }

        Job job = jobRepository.getOne(report.getJobId());
        String jobType = job.getJobType() == (byte) 0 ? "JB" : "OF" ;
        if (Objects.nonNull(job.getSnsCheckOptionBeforePosting()) && job.getSnsCheckOptionBeforePosting() == (byte) 1) {
            sendMessageService.sendMessageToClientFromAdmin(
                    report.getJobId(),
                    report.getModelId(),
                    String.format(DETAILED_CLIENT_JOB_INFO_SCREEN_4_URL, jobType + BigIntObfuscator.obfuscate(report.getJobId()), "&tabReport=true"),
                    String.format(message, snsPostService.getNumberFullWidth(index)),
                    CONFIRMATION_BUTTON_CLICKED_MESSAGE);
        }


        ClientDto client = clientRepository.getNameAndEmail(report.getJobId());

        mailerService.sendMail(Crypto.decrypt(client.getEmail()),
                "お知らせ｜クラウドキャスティング｜事務局から新しいメッセージを受信しました",
                mailMessageService.makeBodyEmailWhenRegisterSnsPost(client.getName())
        );

        return snsPostReportMapper.createReportListAtFirstResponse(reportList);
    }

    public SnsPostReport findById(Long snsPostReportId) {

        return snsPostReportRepository.findById(snsPostReportId)
                .orElseThrow(() -> new BCCException("Could not find sns post report with id: " + snsPostReportId));
    }

    public SnsPostReportDetailResponse getInfoDetail(Long reportId, Long jobId, Long modelId, HttpServletRequest request, boolean isGetAll) {

        boolean isView = roleService.handleRole(request, Role.MODEL) || (roleService.handleRole(request, Role.ORGANIZER) && isGetAll);
        List<SnsPostReport> reportList = isView ?
                snsPostReportRepository.findAllByJobIdAndModelId(jobId, modelId) :
                snsPostReportRepository.findAllByJobIdAndModelIdAndStatusNot(jobId, modelId, 0);

        SnsPostInsight insight = snsPostInsightRepository.findByReportId(reportId).orElse(null);

        return snsPostReportMapper.createReportDetailResponse(reportId, reportList, insight);
    }

    public void downloadSnsPostReportCsvByJobId(HttpServletResponse response, String jobId) throws Exception {
        List<SnsPostReportCsv> list = snsPostReportRepository.downloadSnsPostReportCsvByJobId(jobId);
        downloadSnsPostReportCsv(response, list);
    }

    private void downloadSnsPostReportCsv(HttpServletResponse response, List<SnsPostReportCsv> list) throws Exception {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), Charset.forName("Shift_JIS"))) {
            writer.write(
                    "オファーID,オファー名,社名,キャスト名,プロフィールコード,投稿内容,報告日時\n");
            for (SnsPostReportCsv row : list) {
                String offerId = Objects.isNull(row.getOfferId()) ? "" : row.getOfferId();
                String offerName = Objects.isNull(row.getOfferName()) ? "" : row.getOfferName();
                String clientName = Objects.isNull(row.getClientName()) ? "" : row.getClientName();
                String castName = Objects.isNull(row.getCastName()) ? "" : row.getCastName();
                String profileCode = Objects.isNull(row.getProfileCode() ) ? "" : row.getProfileCode() ;
                String submittedAt = Objects.isNull(row.getSubmittedAt()) ? "" : row.getSubmittedAt().format(formatter);
                String postUrl = row.getPostUrl();
                writer.write(offerId
                        + "," + offerName
                        + "," + clientName
                        + "," + castName
                        + "," + profileCode
                        + "," + postUrl
                        + "," + submittedAt
                        + "\n");
            }
            writer.flush();
        }
    }

    public Page<SnsPostReportSearchResponse> getSnsPostReportSearch(SnsPostSearchRequest request) {
        return snsPostReportRepository.searchSnsPostReport(request);
    }

    public int countReportForAdmin(){
        return snsPostReportRepository.countSnsPostReportByStatusGreaterThan(0);
    }
}
