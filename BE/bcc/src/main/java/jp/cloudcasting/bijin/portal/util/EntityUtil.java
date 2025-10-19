package jp.cloudcasting.bijin.portal.util;

import jp.cloudcasting.bijin.common.exception.BCCEntityConflictException;
import org.apache.commons.beanutils.PropertyUtils;

import java.lang.reflect.InvocationTargetException;

public class EntityUtil {
    public static void checkVersion(Object entity, Long version) {
        try {
            if (!version.equals(PropertyUtils.getProperty(entity, "version"))) {
                throw new BCCEntityConflictException("Entity version conflicted.");
            }
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
}
