package jp.cloudcasting.bijin.common.enums.admin.agency;

import jp.cloudcasting.bijin.common.enums.CancelType;

public enum AuthorityLevel {
    WEAK("弱", 1),
    POWERFUL("強", 2),
    ;

    private final String typeText;
    private final Integer typeNumber;

    AuthorityLevel(String typeText, Integer typeNumber) {
        this.typeText = typeText;
        this.typeNumber = typeNumber;
    }

    /**
     * Get type text
     *
     * @param typeNumber number style format
     * @return type text
     */
    public static String getTypeText(int typeNumber) {
        for (AuthorityLevel authorityLevel : AuthorityLevel.values()) {
            if (authorityLevel.typeNumber == typeNumber) {
                return authorityLevel.typeText;
            }
        }
        return "";
    }

}
