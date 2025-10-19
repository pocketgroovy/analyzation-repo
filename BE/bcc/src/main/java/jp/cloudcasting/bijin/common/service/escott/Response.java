package jp.cloudcasting.bijin.common.service.escott;

import lombok.Data;
import org.apache.http.client.utils.URLEncodedUtils;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Data
class Response {
    private String transactionId;
    private String transactionDate;
    private String operateId;
    private String processId;
    private String processPass;
    private String companyCd;
    private String approveNo;
    private String merchantFree1;
    private String merchantFree2;
    private String merchantFree3;
    private Set<ResponseCode> responseCodes;

    Response(String response) {
        URLEncodedUtils
                .parse(response, StandardCharsets.UTF_8)
                .stream()
                .forEach(p -> setProperty(this, p.getName(), p.getValue()));
    }

    private static void setProperty(Response response, String name, String value) {
        switch (name) {
            case "TransactionId":   response.setTransactionId(value);   break;
            case "TransactionDate": response.setTransactionDate(value); break;
            case "OperateId":       response.setOperateId(value);       break;
            case "ProcessId":       response.setProcessId(value);       break;
            case "ProcessPass":     response.setProcessPass(value);     break;
            case "CompanyCd":       response.setCompanyCd(value);       break;
            case "ApproveNo":       response.setApproveNo(value);       break;
            case "MerchantFree1":   response.setMerchantFree1(value);   break;
            case "MerchantFree2":   response.setMerchantFree2(value);   break;
            case "MerchantFree3":   response.setMerchantFree3(value);   break;
            case "ResponseCd":
                response.setResponseCodes(Arrays.stream(value.split("\\|"))
                        .map(ResponseCode::valueOf)
                        .collect(Collectors.toSet()));
                break;
            default:
                // それ以外は無視
                break;
        }
    }
}