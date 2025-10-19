package jp.cloudcasting.bijin.v2.config.web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * {@link jp.cloudcasting.bijin.portal.dto.AuthModelDto#getUserId()}
 * id of model table
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface UserId {
}
