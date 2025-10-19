package jp.cloudcasting.bijin.portal.service.sns.post.report;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import javax.servlet.http.HttpServletRequest;

import jp.cloudcasting.bijin.common.entity.SnsPostInsight;
import jp.cloudcasting.bijin.common.entity.SnsPostReport;
import jp.cloudcasting.bijin.common.repository.ClientRepository;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.sns.post.insight.SnsPostInsightRepository;
import jp.cloudcasting.bijin.common.repository.sns.post.report.SnsPostReportRepository;
import jp.cloudcasting.bijin.common.service.RoleService;
import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.Constants.User.Role;
import jp.cloudcasting.bijin.portal.model.sns.post.report.mapper.SnsPostReportMapper;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportDetailResponse;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.service.message.SendMessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SnsPostReportServiceTest {

    @Mock
    private SnsPostReportRepository snsPostReportRepository;

    @Mock
    private SnsPostInsightRepository snsPostInsightRepository;

    @Mock
    private RoleService roleService;

    @Mock
    private SnsPostReportMapper snsPostReportMapper;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private MailerService mailerService;

    @Mock
    private MailMessageService mailMessageService;

    @Mock
    private SendMessageService sendMessageService;

    @Mock
    private SnsPostService snsPostService;

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private SnsPostReportService snsPostReportService;

    private SnsPostReportDetailResponse expectedResponse;

    private Long reportId;

    private Long jobId;

    private Long modelId;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        reportId = new Random().nextLong();
        jobId = new Random().nextLong();
        modelId = new Random().nextLong();
        Long snsPostReportId = new Random().nextLong();
        Long snsPostInsightId = new Random().nextLong();
        String name = "cloudcasting";
        Integer status =  new Random().nextInt();
        String postUrl = "https://new-url.com";
        String imageReportName = "img";
        List<String> imageInsightList = new ArrayList<>();
        expectedResponse = new SnsPostReportDetailResponse(snsPostReportId, snsPostInsightId, name, jobId, modelId, status, postUrl, imageReportName, imageInsightList);
    }

    // Role == Role.MODEL
    @Test
    void getInfoDetail_caseModelRole_test() {
        // prepare
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(roleService.handleRole(any(), eq(Role.MODEL))).thenReturn(true);

        List<SnsPostReport> reportList = new ArrayList<>();
        reportList.add(new SnsPostReport());
        when(snsPostReportRepository.findAllByJobIdAndModelId(any(), any())).thenReturn(reportList);

        SnsPostInsight insight = new SnsPostInsight();
        when(snsPostInsightRepository.findByReportId(reportId)).thenReturn(Optional.of(insight));

        when(snsPostReportMapper.createReportDetailResponse(reportId, reportList, insight)).thenReturn(expectedResponse);

        // do
        SnsPostReportDetailResponse response = snsPostReportService.getInfoDetail(reportId, jobId, modelId, request, false);

        // verify
        assertEquals(expectedResponse, response);
    }

    // Role == Role.ORGANIZER & isGetAll == true
    @Test
    void getInfoDetail_caseOrganizerRoleAndIsGetAllIsTrue_test() {
        // prepare
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(roleService.handleRole(any(), eq(Role.ORGANIZER))).thenReturn(true);

        List<SnsPostReport> reportList = new ArrayList<>();
        reportList.add(new SnsPostReport());
        when(snsPostReportRepository.findAllByJobIdAndModelId(any(), any())).thenReturn(reportList);

        SnsPostInsight insight = new SnsPostInsight();
        when(snsPostInsightRepository.findByReportId(reportId)).thenReturn(Optional.of(insight));

        when(snsPostReportMapper.createReportDetailResponse(reportId, reportList, insight)).thenReturn(expectedResponse);

        // do
        SnsPostReportDetailResponse response = snsPostReportService.getInfoDetail(reportId, jobId, modelId, request, true);

        // verify
        assertEquals(expectedResponse, response);
    }

    // Role == Role.ORGANIZER & isGetAll == false
    @Test
    void getInfoDetail_caseOthersRoleAndIsGetAllFalse_test() {
        // prepare
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(roleService.handleRole(request, Role.ORGANIZER)).thenReturn(true);

        List<SnsPostReport> reportList = new ArrayList<>();
        reportList.add(new SnsPostReport());
        when(snsPostReportRepository.findAllByJobIdAndModelIdAndStatusNot(jobId, modelId, 0)).thenReturn(reportList);

        SnsPostInsight insight = new SnsPostInsight();
        when(snsPostInsightRepository.findByReportId(reportId)).thenReturn(Optional.of(insight));

        when(snsPostReportMapper.createReportDetailResponse(reportId, reportList, insight)).thenReturn(expectedResponse);

        // do
        SnsPostReportDetailResponse response = snsPostReportService.getInfoDetail(reportId, jobId, modelId, request, false);

        // verify
        assertEquals(expectedResponse, response);
    }

    // Role != Role.MODEL, Role != Role.ORGANIZER & isGetAll == true
    @Test
    void getInfoDetail_caseOtherRoleAndIsGetAllIsTrue_test() {
        // prepare
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(roleService.handleRole(any(), eq(Role.CLIENT))).thenReturn(false);

        List<SnsPostReport> reportList = new ArrayList<>();
        reportList.add(new SnsPostReport());
        when(snsPostReportRepository.findAllByJobIdAndModelIdAndStatusNot(jobId, modelId, 0)).thenReturn(reportList);

        SnsPostInsight insight = new SnsPostInsight();
        when(snsPostInsightRepository.findByReportId(reportId)).thenReturn(Optional.of(insight));

        when(snsPostReportMapper.createReportDetailResponse(reportId, reportList, insight)).thenReturn(expectedResponse);

        // do
        SnsPostReportDetailResponse response = snsPostReportService.getInfoDetail(reportId, jobId, modelId, request, true);

        // verify
        assertEquals(expectedResponse, response);
    }
}
