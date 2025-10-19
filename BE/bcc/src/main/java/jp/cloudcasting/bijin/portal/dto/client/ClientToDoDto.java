package jp.cloudcasting.bijin.portal.dto.client;

import lombok.Data;
import lombok.ToString;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
@ToString
public class ClientToDoDto {

    private boolean hasApprovedOffers;
    private boolean hasUnreadMessages;
    private boolean hasUnselectOffers;
    private boolean hasUnsettleOffers;
    private boolean hasStartNearlyOffers;
    private boolean hasFinishOffers;
    private boolean hasUnreadCastRecommend;

    public boolean hasToDo() {
        if (hasApprovedOffers || hasUnreadMessages || hasUnselectOffers || hasUnsettleOffers || hasStartNearlyOffers || hasFinishOffers || hasUnreadCastRecommend) {
            return true;
        } else {
            return false;
        }
    }

}
