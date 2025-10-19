package jp.cloudcasting.bijin.v2.config.swagger;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import io.swagger.v3.oas.models.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.web.method.HandlerMethod;

/**
 * Auto generate summary from controller method name
 */
public class SummaryOperationCustomizer implements OperationCustomizer {

    private static final SummaryNaming SUMMARY_NAMING = new SummaryNaming();

    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        if (StringUtils.isBlank(operation.getSummary())) {
            operation.setSummary(SUMMARY_NAMING.translate(handlerMethod.getMethod().getName()));
        }
        return operation;
    }

    private static class SummaryNaming extends PropertyNamingStrategy.SnakeCaseStrategy {

        @Override
        public String translate(String propertyName) {
            return StringUtils.capitalize(super.translate(propertyName).replace("_", " "));
        }
    }
}
