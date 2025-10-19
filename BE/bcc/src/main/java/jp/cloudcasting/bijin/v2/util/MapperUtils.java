package jp.cloudcasting.bijin.v2.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.*;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MapperUtils {

    public static final ObjectMapper MAPPER = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public static Map<String, Object> toMap(Object obj) {
        if (obj instanceof Map) {
            return (Map<String, Object>) obj;
        }
        return MAPPER.convertValue(obj, new TypeReference<Map<String, Object>>() {});
    }

    /**
     * Get list value from a map object of a key
     * @param map example: map has data as Map<key, List<targetType>
     * @param key key wants to get data
     * @param targetType The data type of the List you want to get
     * @return
     * @param <T>
     */
    public static <T> List<T> getObjectListFromMap(Map<String, Object> map, String key, Class<T> targetType) {
        List<T> result = new ArrayList<>();

        if (map.containsKey(key)) {
            Object obj = map.get(key);
            if (obj instanceof List<?>) {
                List<?> list = (List<?>) obj;
                for (Object item : list) {
                    if (targetType.isInstance(item)) {
                        T castedItem = targetType.cast(item);
                        result.add(castedItem);
                    }
                }
            }
        }

        return result;
    }
}
