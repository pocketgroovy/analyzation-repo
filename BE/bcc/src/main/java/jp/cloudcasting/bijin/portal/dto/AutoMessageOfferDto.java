package jp.cloudcasting.bijin.portal.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AutoMessageOfferDto {
    private Byte offerStatus;
    private String autoMessage;
    private Byte receiverType;

    public AutoMessageOfferDto() {
    }

    public AutoMessageOfferDto(Byte offerStatus, String autoMessage) {
        this.offerStatus = offerStatus;
        this.autoMessage = autoMessage;
    }
}
