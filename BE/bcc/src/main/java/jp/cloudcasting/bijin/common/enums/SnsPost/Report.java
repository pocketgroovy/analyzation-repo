package jp.cloudcasting.bijin.common.enums.SnsPost;

import java.util.Objects;

public enum Report {
    DRAFT(0), SENT_WITHOUT_INSIGHT(1), SENT_WITH_INSIGHT(2);
    private final int status;

    Report(int status) {
        this.status = status;
    }

    public static boolean existStatus(Integer number) {
        if (Objects.isNull(number)) {
            return false;
        }
        for (Report report : values()) {
            if (report.status == number) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSent(Integer status){
        if (Objects.isNull(status)) {
            return false;
        }
        return status.intValue() > DRAFT.status;
    }
}
