package jp.cloudcasting.bijin.portal.util;


import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;

public class PageUtil {
    
    public static Direction toDirection(String order) {
        return order != null && "desc".compareToIgnoreCase(order) == 0
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;
    }
    
    public static Sort toSort(String column, String order) {
        return column != null
                ? new Sort(toDirection(order), column)
                : null;
    }
}