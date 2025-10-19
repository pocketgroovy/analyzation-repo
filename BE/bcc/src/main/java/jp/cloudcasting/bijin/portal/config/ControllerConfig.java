package jp.cloudcasting.bijin.portal.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * リクエストの日時を LocalDate に変換する設定
 * @see <a href="http://www.slideshare.net/shintanimoto/spring-boot10">spring-boot10</a>
 */
@Configuration
public class ControllerConfig {
        // LocalDateフィルタ設定
        // @see http://www.slideshare.net/shintanimoto/spring-boot10
        /** 日付フォーマット */
        protected static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        /** 日付パースフォーマット */
        protected static final DateTimeFormatter DATE_PARSER = DateTimeFormatter.ofPattern("y[-][/]M[-][/]d");

        @Bean
        public Jackson2ObjectMapperBuilder jacksonBuilder() {
            return Jackson2ObjectMapperBuilder.json()
                    .indentOutput(true)
                    .serializerByType(LocalDate.class, new JsonSerializer<LocalDate>() {
                        @Override
                        public void serialize(LocalDate value, JsonGenerator generator, SerializerProvider provider)
                                throws IOException {
                            generator.writeString(value.format(DATE_FORMATTER));
                        }
                    }).deserializerByType(LocalDate.class, new JsonDeserializer<LocalDate>() {
                        @Override public LocalDate deserialize(JsonParser parser, DeserializationContext context)
                                throws IOException {
                            return LocalDate.parse(parser.getValueAsString(), DATE_PARSER);
                        }
                    }).modules(new JavaTimeModule());
        }
}
