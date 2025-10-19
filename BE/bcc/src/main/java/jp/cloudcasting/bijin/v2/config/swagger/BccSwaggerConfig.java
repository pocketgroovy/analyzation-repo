package jp.cloudcasting.bijin.v2.config.swagger;

import static org.springdoc.core.Constants.SPRINGDOC_SWAGGER_UI_ENABLED;

import io.swagger.v3.oas.models.media.Schema;
import java.util.Map;
import java.util.TreeMap;
import jp.cloudcasting.bijin.v2.config.web.UserId;
import org.springdoc.core.SpringDocUtils;
import org.springdoc.core.customizers.OpenApiCustomiser;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.ModelAttribute;

@Configuration
@ConditionalOnProperty(name = SPRINGDOC_SWAGGER_UI_ENABLED, matchIfMissing = true)
public class BccSwaggerConfig {
    static {
        SpringDocUtils.getConfig().addAnnotationsToIgnore(UserId.class).addAnnotationsToIgnore(ModelAttribute.class);
    }

    @Bean
    public SummaryOperationCustomizer summaryOperationCustomizer() {
        return new SummaryOperationCustomizer();
    }

    @Bean
    public LengthCustomizer lengthPropertyCustomizer() {
        return new LengthCustomizer();
    }

    @Bean
    public PageableParameterCustomizer pageableParameterCustomizer() {
        return new PageableParameterCustomizer();
    }

    @Bean
    @SuppressWarnings("rawtypes")
    public OpenApiCustomiser sortSchemasAlphabetically() {
        return openApi -> {
            Map<String, Schema> schemas = openApi.getComponents().getSchemas();
            Map<String, Schema> sortedSchemas = new TreeMap<>();
            schemas.keySet().stream().sorted().forEach(k -> sortedSchemas.put(k, schemas.get(k)));
            openApi.getComponents().setSchemas(sortedSchemas);
        };
    }
}
