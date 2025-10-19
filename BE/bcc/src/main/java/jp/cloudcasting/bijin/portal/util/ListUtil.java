package jp.cloudcasting.bijin.portal.util;

import java.util.*;

public class ListUtil {

    /**
     * Listの要素をランダムに並び替えて、指定された要素数を返す
     * @param <T>
     * @param list
     * @param size
     * @return resultList
     */
    public static <T> List<T> shuffleList(List<T> list, int size) {
        if (list == null) {
            return null;
        } else if (list.size() <= 0 ||  size <= 0) {
            return null;
        }
        if (size > list.size()) {
            size = list.size();
        }
        Collections.shuffle(list);
        List<T> resultList = list.subList(0, size);
        return resultList;
    }
}
