package jp.cloudcasting.bijin.v2.client.invoice;

import java.net.URI;
import jp.cloudcasting.bijin.v2.client.invoice.model.ISearchResult;
import jp.cloudcasting.bijin.v2.client.invoice.model.ISearchTaxQuery;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import jp.cloudcasting.bijin.v2.util.HttpUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class InvoiceClient {

    private static final String JSON_TYPE = "21";

    private final InvoiceProperties properties;
    private final RestTemplate restTemplate = HttpUtils.createRestTemplate();

    public ISearchResult getTax(String number) {
        ISearchTaxQuery query = new ISearchTaxQuery();
        query.setId(properties.getApplicationId());
        query.setNumber("T" + number);
        query.setType(JSON_TYPE);
        URI uri = HttpUtils.getUri(properties.getBaseUri(), "/num", query);
        return callGetRequest(uri, new ParameterizedTypeReference<ISearchResult>() {});
    }

    private <T> T callGetRequest(URI uri, ParameterizedTypeReference<T> typeRef) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        RequestEntity<T> request = new RequestEntity<>(headers, HttpMethod.GET, uri);
        try {
            ResponseEntity<T> response = restTemplate.exchange(request, typeRef);
            return response.getBody();
        } catch (Exception e) {
            throw ErrorCode.INVOICE_CLIENT_ERROR.asException(e);
        }
    }
}
