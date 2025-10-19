package jp.cloudcasting.bijin.v2.util;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import org.springframework.lang.Nullable;

public class DbUtils {

    @Nullable
    public static <T> T findFirst(TypedQuery<T> query) {
        List<T> list = query.setMaxResults(1).getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    public static void insertAll(EntityManager em, List<?> entities) {
        entities.forEach(em::persist);
    }
}
