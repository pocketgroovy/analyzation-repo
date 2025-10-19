package jp.cloudcasting.bijin.portal.controller.api;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.mail.MessagingException;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.common.service.RoleService;
import jp.cloudcasting.bijin.portal.Constants.User.Role;
import jp.cloudcasting.bijin.portal.model.sns.post.report.request.RegistrationSnsPostReportForm;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportAtFirstResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportDetailResponse;
import jp.cloudcasting.bijin.portal.service.sns.post.report.SnsPostReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class BijinSnsPostReportRestControllerTest {

    private SnsPostReportAtFirstResponse snsPostReportAtFirstResponse;

    private Long jobId;

    private Long modelId;

    private Long snsPostReportId;

    private boolean isGetAll;

    @Mock
    private RoleService roleService;

    @Mock
    private SnsPostReportService snsPostReportService;

    @Mock
    private Ok ok;

    @InjectMocks
    private BijinSnsPostReportRestController bijinSnsPostReportRestController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this); // Initialize annotated mocks
        snsPostReportAtFirstResponse = new SnsPostReportAtFirstResponse(0L, 0L, 0L, "", 0);
        jobId = 1L;
        modelId = 1L;
        snsPostReportId = 1L;
        isGetAll = false;
    }

    @Test
    void createDraft_caseValidRole_test() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Mock roleService to return true for valid roles
        when(roleService.handleRole(request, new String[] {Role.MODEL, Role.ORGANIZER})).thenReturn(true);

        // Mock snsPostReportService to return a list of responses
        List<SnsPostReportAtFirstResponse> mockResponses = Collections.singletonList(snsPostReportAtFirstResponse);
        when(snsPostReportService.saveAndGetAllAtFirst(jobId, modelId)).thenReturn(mockResponses);

        // Mock ok.response to return a ResponseEntity
        ResponseEntity<BaseResponseDto> expectedResponseEntity = ResponseEntity.ok().build();
        when(ok.response(mockResponses)).thenReturn(expectedResponseEntity);

        ResponseEntity<BaseResponseDto> response = bijinSnsPostReportRestController.createDraft(jobId, modelId, request);

        assertEquals(expectedResponseEntity, response);
    }

    @Test
    void createDraft_caseInvalidRole_test() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        // Mock roleService to return false for invalid roles
        when(roleService.handleRole(request, new String[] {Role.CLIENT, Role.ALLIANCE, Role.ADMIN, Role.MANAGE_ADMIN, Role.SUPER_ADMIN, Role.USER})).thenReturn(false);

        assertThrows(BCCException.class, () -> {
            bijinSnsPostReportRestController.createDraft(jobId, modelId, request);
        });
    }

    @Test
    void findAllAtFirst_caseValidRole_test() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Mock roleService to return true for valid roles
        when(roleService.handleRole(request, new String[] {Role.CLIENT, Role.MODEL, Role.ORGANIZER, Role.ALLIANCE})).thenReturn(true);

        // Mock snsPostReportService to return a list of responses
        List<SnsPostReportAtFirstResponse> mockResponses = Collections.singletonList(snsPostReportAtFirstResponse);
        when(snsPostReportService.findAllAtFirst(jobId, modelId, request, true)).thenReturn(mockResponses);

        // Mock ok.response to return a ResponseEntity
        ResponseEntity<BaseResponseDto> expectedResponseEntity = ResponseEntity.ok().build();
        when(ok.response(mockResponses)).thenReturn(expectedResponseEntity);

        ResponseEntity<BaseResponseDto> response = bijinSnsPostReportRestController.findAllAtFirst(jobId, modelId, true, request);

        assertEquals(expectedResponseEntity, response);
    }

    @Test
    void findAllAtFirst_caseInvalidRole_test() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        // Mock roleService to return false for invalid roles
        when(roleService.handleRole(request, new String[] {Role.ADMIN, Role.MANAGE_ADMIN, Role.SUPER_ADMIN, Role.USER})).thenReturn(false);

        assertThrows(BCCException.class, () -> {
            bijinSnsPostReportRestController.findAllAtFirst(jobId, modelId, true, request);
        });
    }

    @Test
    void registerReport_caseValidRole_test() throws MessagingException {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Mock roleService to return true for valid roles
        when(roleService.handleRole(request, new String[] {Role.MODEL, Role.ORGANIZER})).thenReturn(true);

        RegistrationSnsPostReportForm registrationForm = new RegistrationSnsPostReportForm(1L, null, new MultipartFile() {
            @Override
            public String getName() {
                return null;
            }

            @Override
            public String getOriginalFilename() {
                return null;
            }

            @Override
            public String getContentType() {
                return null;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public long getSize() {
                return 0;
            }

            @Override
            public byte[] getBytes() throws IOException {
                return new byte[0];
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return null;
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {

            }
        });

        registrationForm.validateForm();

        List<SnsPostReportAtFirstResponse> mockResponses = Collections.singletonList(snsPostReportAtFirstResponse);
        when(snsPostReportService.registerReport(registrationForm)).thenReturn(mockResponses);

        // Mock ok.response to return a ResponseEntity
        ResponseEntity<BaseResponseDto> expectedResponseEntity = ResponseEntity.ok().build();
        when(ok.response(mockResponses)).thenReturn(expectedResponseEntity);

        ResponseEntity<BaseResponseDto> result = bijinSnsPostReportRestController.registerReport(registrationForm, request);

        assertEquals(expectedResponseEntity, result);
    }


    @Test
    void registerReport_caseInvalidRole_test() throws MessagingException {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Mock roleService to return false for invalid role
        when(roleService.handleRole(request, new String[]{Role.CLIENT, Role.ALLIANCE, Role.ADMIN, Role.MANAGE_ADMIN, Role.SUPER_ADMIN, Role.USER})).thenReturn(false);

        RegistrationSnsPostReportForm registrationForm = new RegistrationSnsPostReportForm();

        assertThrows(BCCException.class, () -> {
            bijinSnsPostReportRestController.registerReport(registrationForm, request);
        });
    }

    @Test
    void getSnsPostDraftDetail_caseValidRole_test() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Mock roleService to return true for valid roles
        when(roleService.handleRole(request, new String[] {Role.CLIENT, Role.MODEL, Role.ORGANIZER, Role.ALLIANCE})).thenReturn(true);

        SnsPostReportDetailResponse mockResponse = new SnsPostReportDetailResponse(
                1L,          // snsPostReportId
                2L,          // snsPostInsightId
                "TestName",  // name
                3L,          // jobId
                4L,          // modelId
                0,           // status
                "TestUrl",   // postUrl
                "TestImage", // imageReportName
                Arrays.asList("Image1", "Image2") // imageInsightList
        );
        when(snsPostReportService.getInfoDetail(snsPostReportId, jobId, modelId, request, isGetAll)).thenReturn(mockResponse);

        // Mock ok.response to return a ResponseEntity
        ResponseEntity<BaseResponseDto> expectedResponseEntity = ResponseEntity.ok().build();
        when(ok.response(mockResponse)).thenReturn(expectedResponseEntity);

        ResponseEntity<BaseResponseDto> result = bijinSnsPostReportRestController.getSnsPostDraftDetail(snsPostReportId, jobId, modelId, isGetAll, request);
        assertEquals(expectedResponseEntity, result);
    }

    @Test
    void getSnsPostDraftDetail_caseInvalidRole_test() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Mock roleService to return false for valid role
        when(roleService.handleRole(request, new String[] {Role.ADMIN, Role.MANAGE_ADMIN, Role.SUPER_ADMIN, Role.USER})).thenReturn(false);

        assertThrows(BCCException.class, () -> {
            bijinSnsPostReportRestController.getSnsPostDraftDetail(snsPostReportId, jobId, modelId, isGetAll, request);
        });
    }
}
