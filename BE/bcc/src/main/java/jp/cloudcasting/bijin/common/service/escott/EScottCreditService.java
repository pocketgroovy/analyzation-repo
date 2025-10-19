package jp.cloudcasting.bijin.common.service.escott;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import jp.cloudcasting.bijin.common.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jp.cloudcasting.bijin.common.entity.EscottPayment;
import jp.cloudcasting.bijin.common.exception.GCSCreditServiceException;
import jp.cloudcasting.bijin.common.exception.GCSEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.EscottPaymentRepository;
import jp.cloudcasting.bijin.common.service.CreditService;


/**
 * e-SCOTT Smart クレジットカード決済サービス
 *
 * by Sony Payment
 */
@Service
public class EScottCreditService implements CreditService {

    private static final String SINGLE_PAYMENT = "01"; // 一回払い固定

    @Autowired
    EScottSettings settings;

    @Autowired
    HttpHelper httpHelper;

    @Autowired
    EscottPaymentRepository escottPaymentRepository;

    /**
     * 指定したカードが利用可能かをチェックする
     */
    @Override
    public void check(CreditCardCheckDto cardDto) {
        post(createCheckRequest(cardDto));
    }

    /**
     * 与信取得
     */
    @Override
    public void auth(CreditCardAuthDto cardDto) {
        Response response = post(createAuthRequest(cardDto));
        savePayment(new EscottPayment(), response);
    }

    /**
     * 売上確定処理
     */
    @Override
    public void capture(CreditCardCaptureDto cardDto) {
        EscottPayment escottPayment = findPayment(cardDto.getOrderId());
        validateStatus(escottPayment, Operation.AUTH);
        Response response = post(createCaptureRequest(cardDto, escottPayment));
        savePayment(escottPayment, response);
    }
    

    /**
     * 取引取消
     */
    @Override
    public void delete(CreditCardDeleteDto cardDto) {
        EscottPayment escottPayment = findPayment(cardDto.getOrderId());
        validateStatus(escottPayment, Operation.AUTH, Operation.CAPTURE);
        Response response = post(createDeleteRequest(cardDto, escottPayment));
        savePayment(escottPayment, response);
    }

    @Override
    public void deleteCCI(CreditCardDeleteDto cardDto) {
        EscottPayment escottPayment = findPayment(cardDto.getOrderId());
        validateStatus(escottPayment, Operation.AUTH, Operation.CAPTURE, Operation.CHANGE);
        Response response = post(createDeleteRequest(cardDto, escottPayment));
        savePayment(escottPayment, response);
    }

    @Override
    public void change(CreditCardChangeDto cardDto) {
        EscottPayment escottPayment = findPayment(cardDto.getOrderId());
        validateStatus(escottPayment, Operation.AUTH, Operation.CAPTURE, Operation.CHANGE);
        Response response = post(createChangeRequest(cardDto, escottPayment));
        savePayment(escottPayment, response);
    }

    // ステータスチェック
    private void validateStatus(EscottPayment state, Operation... allowStates) {
        if (Arrays.stream(allowStates).noneMatch(s -> s.getId().equals(state.getOperateId()))) {
            throw new GCSCreditServiceException("Credit Status Error");
        }
    }

    // チェックリクエスト作成
    private MasterRequest createCheckRequest(CreditCardCheckDto cardDto) {
        MasterRequest request = httpHelper.createMasterRequest(Operation.CHECK);
        request.setToken(cardDto.getToken());
        return request;
    }

    // 与信リクエスト作成
    private MasterRequest createAuthRequest(CreditCardAuthDto cardDto) {
        MasterRequest request = httpHelper.createMasterRequest(Operation.AUTH);
        request.setToken(cardDto.getToken());
        request.setAmount(cardDto.getAmount().toString());
        request.setMerchantFree2(cardDto.getOrderId().toString());
        request.setPayType(SINGLE_PAYMENT);
        return request;
    }
    
    // 売上確定リクエスト作成
    private ProcessRequest createCaptureRequest(CreditCardCaptureDto cardDto, EscottPayment escottPayment) {
        ProcessRequest request = httpHelper.createProcessRequest(Operation.CAPTURE);
        request.setProcessId(escottPayment.getProcessId());
        request.setProcessPass(escottPayment.getProcessPass());
        request.setMerchantFree2(cardDto.getOrderId().toString());
        request.setSalesDate(cardDto.getSalesDate().format(DateTimeFormatter.BASIC_ISO_DATE));
        return request;
    }
    
    // キャンセルリクエスト作成
    private ProcessRequest createDeleteRequest(CreditCardDeleteDto cardDto, EscottPayment escottPayment) {
        ProcessRequest request = httpHelper.createProcessRequest(Operation.DELETE);
        request.setProcessId(escottPayment.getProcessId());
        request.setProcessPass(escottPayment.getProcessPass());
        request.setMerchantFree2(cardDto.getOrderId().toString());
        return request;
    }

    // キャンセルリクエスト作成
    private ProcessRequest createChangeRequest(CreditCardChangeDto cardDto, EscottPayment escottPayment) {
        ProcessRequest request = httpHelper.createProcessRequest(Operation.CHANGE);
        request.setProcessId(escottPayment.getProcessId());
        request.setProcessPass(escottPayment.getProcessPass());
        request.setAmount(cardDto.getAmount().toString());
        request.setMerchantFree2(cardDto.getOrderId().toString());
        return request;
    }

    // payment エンティティ取得
    private EscottPayment findPayment(Long orderId) {
        EscottPayment escottPayment = escottPaymentRepository.findOneByOrderId(orderId);
        if (escottPayment != null) {
            return escottPayment;
        }
        throw new GCSEntityNotFoundException(String.format("Payment process not found. orderId: %d", orderId));
    }

    // リクエスト送信
    private Response post(Object request) {
        Response response = httpHelper.post(request);
        Set<ResponseCode> responseCodes = response.getResponseCodes();
        if (responseCodes.contains(ResponseCode.OK)) {
            return response;
        }
        String message = responseCodes.stream().map(ResponseCode::getDescription).collect(Collectors.joining("\n"));
        throw new GCSCreditServiceException(message);
    }

    // payment エンティティ保存
    private void savePayment(EscottPayment payment, Response response) {
        Date now = new Date();
        payment.setOrderId(Long.parseLong(response.getMerchantFree2()));
        payment.setOperateId(response.getOperateId());
        payment.setProcessId(response.getProcessId());
        payment.setProcessPass(response.getProcessPass());
        payment.setCompanyCode(response.getCompanyCd());
        payment.setApproveNo(response.getApproveNo());
        if (payment.getRegisterDatetime() == null) {
            payment.setRegisterDatetime(now);
        }
        
        if (Objects.equals(response.getOperateId(), Operation.DELETE.getId())) {
            payment.setDeleteFlag(payment.getEscottPaymentId());
        }
        escottPaymentRepository.save(payment);
    }
}
