package jp.cloudcasting.bijin.common.service.escott;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
class HttpHelper {
    private static ObjectMapper mapper = new ObjectMapper();

    @Autowired
    EScottSettings settings;

    MasterRequest createMasterRequest(Operation operation) {
        MasterRequest masterRequest = new MasterRequest();
        masterRequest.setMerchantId(settings.getMerchantId());
        masterRequest.setMerchantPass(settings.getMerchantPassword());
        masterRequest.setTransactionDate(LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE));
        masterRequest.setOperateId(operation.getId());
        masterRequest.setMerchantFree1(settings.getRemarks());
        return masterRequest;
    }

    ProcessRequest createProcessRequest(Operation operation) {
        ProcessRequest processRequest = new ProcessRequest();
        processRequest.setMerchantId(settings.getMerchantId());
        processRequest.setMerchantPass(settings.getMerchantPassword());
        processRequest.setTransactionDate(LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE));
        processRequest.setOperateId(operation.getId());
        processRequest.setMerchantFree1(settings.getRemarks());
        return processRequest;
    }

    Response post(Object request) {
        try {
            HttpEntity<String> result = new RestTemplate().postForEntity(
                    settings.getOnlineUrl(),
                    HttpHelper.toHttpRequest(request),
                    String.class);
            return new Response(result.getBody());
        } catch (HttpClientErrorException e) {
            throw new RuntimeException(e);
        }
    }

    private static HttpEntity<String> toHttpRequest(Object request) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-type","application/x-www-form-urlencoded;charset=utf-8");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = mapper.convertValue(request, Map.class);
        List<NameValuePair> list = map.entrySet().stream()
                .filter(e -> e.getValue() != null)
                .map(e -> new BasicNameValuePair(StringUtils.capitalize(e.getKey()), e.getValue().toString()))
                .collect(Collectors.toList());
        String queryString = URLEncodedUtils.format(list, "UTF-8");
        return new HttpEntity<>(queryString, headers);
    }
}
