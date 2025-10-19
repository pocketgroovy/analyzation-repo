package jp.cloudcasting.bijin.common.enums.recommend;

/**
 * Numbers and texts for reason sending proposal
 */
public enum ReasonSendingProposal {
    BUDGET_NOT_MATCH(1, "予算が合わない"),
    PERIOD_NOT_MATCH(2, "期間が合わない"),
    IMAGE_NOT_MATCH(3, "イメージが合わない"),
    OTHERS(4, "その他");

    private final Integer reasonNumber;
    private final String reasonText;

    ReasonSendingProposal(Integer statusNumber, String statusText) {
        this.reasonNumber = statusNumber;
        this.reasonText = statusText;
    }

    public static String getReasonText(Integer reasonNumber) {
        for (ReasonSendingProposal reason : values()) {
            if (reason.reasonNumber.equals(reasonNumber)) {
                return reason.reasonText;
            }
        }
        return null;
    }
}
