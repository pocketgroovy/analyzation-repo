package jp.cloudcasting.bijin.portal.util;

import jp.cloudcasting.bijin.portal.Constants;
import org.apache.commons.lang3.StringUtils;

public class ValueUtil {
    public static boolean validateMachineDependentCharacter(String element) {
        if (StringUtils.isBlank(element)) {
            return false;
        } else {
            String[] elementList = element.split("");
            for (String ele : elementList) {
                if (Constants.Client.MACHINE_DEPENDENT_CHARACTER.contains(ele)) {
                    return true;
                }
            }
        }
        return false;
    }
}
