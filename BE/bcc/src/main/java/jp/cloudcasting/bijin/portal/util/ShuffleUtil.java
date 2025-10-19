package jp.cloudcasting.bijin.portal.util;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ShuffleUtil {
    
	public static String shuffleString(String string){
	    List<String> letters = Arrays.asList(string.split(""));
	    Collections.shuffle(letters);
	    String shuffled = "";
	    for (String letter : letters) {
	        shuffled += letter;
	    }
	    return shuffled;
	}
}