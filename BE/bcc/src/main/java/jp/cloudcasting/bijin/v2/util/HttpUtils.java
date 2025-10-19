package jp.cloudcasting.bijin.v2.util;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import lombok.experimental.UtilityClass;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriUtils;

@UtilityClass
public class HttpUtils {

    public static final MappingJackson2HttpMessageConverter JSON_CONVERTER = new MappingJackson2HttpMessageConverter();

    static {
        JSON_CONVERTER.setObjectMapper(MapperUtils.MAPPER);
    }

    public static RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().set(0, JSON_CONVERTER);
        return restTemplate;
    }

    public static URI getUri(URI baseUrl, String path) {
        return getUri(baseUrl, path, null);
    }

    public static URI getUri(URI baseUrl, String path, @Nullable Object query) {
        URI uri = URI.create(baseUrl + "/" + path).normalize();
        String queryString = getQueryString(query);
        if (!StringUtils.hasText(queryString)) {
            return uri;
        }
        return URI.create(uri + "?" + queryString);
    }

    public static String getQueryString(Object query) {
        if (query == null) {
            return null;
        }
        if (query instanceof String) {
            return (String) query;
        }
        return MapperUtils
            .toMap(query)
            .entrySet()
            .stream()
            .filter(e -> e.getValue() != null)
            .map(e -> e.getKey() + "=" + escapeValue(e.getValue()))
            .collect(Collectors.joining("&"));
    }

    public static Object escapeValue(Object value) {
        if (value instanceof String) {
            return UriUtils.encode((String) value, StandardCharsets.UTF_8);
        }
        return value;
    }
}
