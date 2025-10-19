package jp.cloudcasting.bijin.portal.helper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Value;
import org.springframework.stereotype.Component;

/**
 * JSON オブジェクトサービス
 * Thymeleaf バインディング時に JSON シリアライズするためのラッパーを提供する
 */
@Component
public class JsonObjectHelper {

    private ObjectMapper mapper = new ObjectMapper();

    /**
     * ファクトリ
     * @param obj シリアライズ対象オブジェクト
     * @return ラッパークラス
     */
    public ToJsonObject generate(Object obj) {
        return new ToJsonObject(obj);
    }
    
    /**
     * toJson() で JSON をStringで出力
     */
    public String toJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * toString() で JSON を出力するラッパークラス
     */
    @Value
    public class ToJsonObject {
        private Object obj;

        @Override
        public String toString() {
            return toJson(obj);
        }
    }
}
