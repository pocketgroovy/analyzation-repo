package jp.cloudcasting.bijin.v2.client.bankcode;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import jp.cloudcasting.bijin.v2.client.bankcode.model.BcBank;
import jp.cloudcasting.bijin.v2.client.bankcode.model.BcBranch;
import jp.cloudcasting.bijin.v2.client.bankcode.model.BcSearchBankQuery;
import jp.cloudcasting.bijin.v2.client.bankcode.model.BcSearchBranchQuery;
import jp.cloudcasting.bijin.v2.client.bankcode.model.BcSearchResult;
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
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * <a href="https://bankcode-jp.com/">BankcodeJP API</a>
 */
@Component
@RequiredArgsConstructor
public class BankcodeClient {

    private static final int GET_ALL_LIMIT = 2000;

    private final BankcodeProperties properties;
    private final RestTemplate restTemplate = HttpUtils.createRestTemplate();

    public List<BcBank> getAllBanks() {
        List<BcBank> banks = new ArrayList<>();
        String cursor = null;
        do {
            BcSearchBankQuery query = new BcSearchBankQuery();
            query.setLimit(GET_ALL_LIMIT);
            query.setSort("code");
            query.setCursor(cursor);
            BcSearchResult<BcBank> searchResult = searchBanks(query);
            banks.addAll(searchResult.getData());
            cursor = searchResult.getNextCursor();
        } while (StringUtils.hasText(cursor));
        return banks;
    }

    public List<BcBranch> getAllBranches(String bankCode) {
        List<BcBranch> branches = new ArrayList<>();
        String cursor = null;
        do {
            BcSearchBranchQuery query = new BcSearchBranchQuery();
            query.setLimit(GET_ALL_LIMIT);
            query.setSort("code");
            query.setCursor(cursor);
            BcSearchResult<BcBranch> searchResult = searchBranches(bankCode, query);
            branches.addAll(searchResult.getData());
            cursor = searchResult.getNextCursor();
        } while (StringUtils.hasText(cursor));
        return branches;
    }

    public BcSearchResult<BcBank> searchBanks(BcSearchBankQuery query) {
        URI uri = HttpUtils.getUri(properties.getBaseUri(), "/banks", query);
        return callGetRequest(uri, new ParameterizedTypeReference<BcSearchResult<BcBank>>() {});
    }

    public BcSearchResult<BcBranch> searchBranches(String bankCode, BcSearchBranchQuery query) {
        String path = "/banks/" + bankCode + "/branches";
        URI uri = HttpUtils.getUri(properties.getBaseUri(), path, query);
        return callGetRequest(uri, new ParameterizedTypeReference<BcSearchResult<BcBranch>>() {});
    }

    private <T> T callGetRequest(URI uri, ParameterizedTypeReference<T> typeRef) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("apikey", properties.getApiKey());
        headers.setContentType(MediaType.APPLICATION_JSON);
        RequestEntity<T> request = new RequestEntity<>(headers, HttpMethod.GET, uri);
        try {
            ResponseEntity<T> response = restTemplate.exchange(request, typeRef);
            return response.getBody();
        } catch (Exception e) {
            throw ErrorCode.BANKCODE_CLIENT_ERROR.asException(e);
        }
    }
}
