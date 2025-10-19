package jp.cloudcasting.bijin.portal.util;


import jp.cloudcasting.bijin.common.exception.BCCFormatException;

public class ParseUtil {
    
    public static Long toLong(String str) {
        try{
            return Long.parseLong(str);
        }catch(NumberFormatException e){
            throw new BCCFormatException(e);
        }
    }

    public static Long toLong(Integer integer) {
       return integer == null ? null : integer.longValue();
    }
}