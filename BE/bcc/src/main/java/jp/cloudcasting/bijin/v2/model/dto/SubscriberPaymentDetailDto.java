package jp.cloudcasting.bijin.v2.model.dto;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import lombok.Data;

@Data
public class SubscriberPaymentDetailDto {

    private String profileCode;
    private String nickname;

    public SubscriberPaymentDetailDto(Subscriber subscriber) {
        this.profileCode = subscriber.getProfileCode();
        this.nickname = subscriber.getNickname();
    }

    public SubscriberPaymentDetailDto(Offer offer) {
        this.profileCode = offer.getTalent().getProfileCode();
        this.nickname = offer.getTalent().getUser().getName();
    }
}
