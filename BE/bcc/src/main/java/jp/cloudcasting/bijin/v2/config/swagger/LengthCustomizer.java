package jp.cloudcasting.bijin.v2.config.swagger;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import java.lang.annotation.Annotation;
import org.hibernate.validator.constraints.Length;
import org.springdoc.core.customizers.ParameterCustomizer;
import org.springdoc.core.customizers.PropertyCustomizer;
import org.springframework.core.MethodParameter;

public class LengthCustomizer implements PropertyCustomizer, ParameterCustomizer {

    @Override
    public Parameter customize(Parameter parameterModel, MethodParameter methodParameter) {
        Length length = methodParameter.getMethodAnnotation(Length.class);
        if (length == null) {
            length = methodParameter.getParameterAnnotation(Length.class);
        }
        if (length != null) {
            updateSchema(parameterModel.getSchema(), length);
        }
        return parameterModel;
    }

    @Override
    public Schema customize(Schema property, AnnotatedType type) {
        if (type.getCtxAnnotations() == null) {
            return property;
        }
        for (Annotation anno : type.getCtxAnnotations()) {
            if (anno instanceof Length) {
                updateSchema(property, (Length) anno);
            }
        }
        return property;
    }

    private static void updateSchema(Schema schema, Length length) {
        if (schema instanceof StringSchema) {
            StringSchema sp = (StringSchema) schema;
            if (length.min() != 0) {
                sp.minLength(length.min());
            }
            if (length.max() != Integer.MAX_VALUE) {
                sp.maxLength(length.max());
            }
        }
    }
}
