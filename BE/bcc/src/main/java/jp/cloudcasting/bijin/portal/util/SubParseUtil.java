package jp.cloudcasting.bijin.portal.util;


import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import jp.cloudcasting.bijin.common.enums.Prefecture;
import org.apache.commons.lang3.StringUtils;

import jp.cloudcasting.bijin.common.exception.BCCFormatException;
import jp.cloudcasting.bijin.portal.Constants;

public class SubParseUtil {
    
    public static byte toByte(String str) {
        try{
            return Byte.parseByte(str);
        }catch(NumberFormatException e){
            throw new BCCFormatException(e);
        }
    }
    
    public static long toLong(String str) {
        try{
            return Long.parseLong(str);
        }catch(NumberFormatException e){
            throw new BCCFormatException(e);
        }
    }
    
    /** Convert Comma Separated String to BigInteger */
	public static BigInteger toBigIntegerFromCommaStr(String str){
    	BigInteger bigIntVal;

		String strVal = StringUtils.deleteWhitespace(StringUtils.remove(str,','));
    	String strRev = StringUtils.reverse(strVal);
    	bigIntVal = new BigInteger(strRev,2);		
		
	    return bigIntVal;
	}
	
    /** Get Prefecture List from BigInteger */
	public static List<String> getPrefectureList(BigInteger bigIntVal) {
		char splitVal[];
		List<String> prefListVal = new ArrayList<String>();

		String seqVal = bigIntVal.toString(2);
		String revSeqVal = StringUtils.reverse(seqVal);
		splitVal = revSeqVal.toCharArray();
		for (int i = 1; i < splitVal.length + 1; i++) {
			if (splitVal[i] == '1') {
				prefListVal.add(Prefecture.getText((byte) i));
			}
		}

		return prefListVal;
	}	
}