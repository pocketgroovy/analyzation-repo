package jp.cloudcasting.bijin.v2.config.swagger;

import io.swagger.v3.oas.models.parameters.Parameter;
import jp.cloudcasting.bijin.v2.model.dto.Pageable;
import org.springdoc.core.customizers.ParameterCustomizer;
import org.springframework.core.MethodParameter;

public class PageableParameterCustomizer implements ParameterCustomizer {

    @Override
    public Parameter customize(Parameter parameterModel, MethodParameter methodParameter) {
        if (Pageable.class.isAssignableFrom(methodParameter.getContainingClass())) {
            if (parameterModel.getName().equals("pageNumber")) {
                parameterModel.setDescription("First page is 1");
            }
            if (parameterModel.getName().equals("pageSize")) {
                parameterModel.setDescription("Default page size is 20");
            }
        }
        return parameterModel;
    }
}
