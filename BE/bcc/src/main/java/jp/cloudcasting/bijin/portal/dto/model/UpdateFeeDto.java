package jp.cloudcasting.bijin.portal.dto.model;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 追加報酬 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class UpdateFeeDto {
    

    private int addFee;
    private boolean increaseFlag;
    private String increaseCondition;
    private Long updateOrderId;


    public UpdateFeeDto(IncreaseRemuneration increaseRemuneration) {
        this(
                increaseRemuneration.getAddFee(),
                increaseRemuneration.isIncreaseFlag(),
                increaseRemuneration.getIncreaseCondition(),
                increaseRemuneration.getUpdateOrderId()
        );
    }

    public UpdateFeeDto(Subscriber subscriber) {
        this(
                subscriber.getAddFee(),
                subscriber.isIncreaseFlag(),
                subscriber.getIncreaseCondition(),
                null
        );
    }

    public UpdateFeeDto(Offer offer) {
        this(
                offer.getAddFee(),
                offer.isIncreaseFlag(),
                offer.getIncreaseCondition(),
                null
        );
    }
}
