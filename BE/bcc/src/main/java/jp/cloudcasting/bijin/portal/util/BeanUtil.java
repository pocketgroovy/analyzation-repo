package jp.cloudcasting.bijin.portal.util;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.PropertyUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.Collection;

public class BeanUtil {

    public static void setIfNotEmpty(Object src, Object dst, String name) {
        try {
            Object value = PropertyUtils.getProperty(src, name);
            if (value == null || "".equals(value)) {
                return;
            }
            BeanUtils.copyProperty(dst, name , value);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    public static void setIfNotEmpty(Object src, Object dst, Collection<String> names) {
        names.stream().forEach(name -> setIfNotEmpty(src, dst, name));
    }
}