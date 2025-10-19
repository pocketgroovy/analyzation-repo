package jp.cloudcasting.bijin.common.enums.SnsPost;

import java.util.Objects;

public enum Draft {
    NOT_REGISTERED(0),
    REGISTERED_NO_RESPONSE(1),
    RESPONDED_NO_NEED_TO_EDIT(2),
    RESPONDED_NEED_TO_EDIT_AND_RESUBMIT(3),
    RESPONDED_EDITED_BUT_NOT_RESUBMITTED(4);

    private int value;

    private Draft(int value) {
        this.value = value;
    }

    public static boolean existStatus(Integer number) {
        if (Objects.isNull(number)) {
            return false;
        }
        for (Draft draft : values()) {
            if (draft.value == number) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSent(Integer status){
        if (Objects.isNull(status)) {
            return false;
        }
        return status.intValue() > NOT_REGISTERED.value;
    }
}