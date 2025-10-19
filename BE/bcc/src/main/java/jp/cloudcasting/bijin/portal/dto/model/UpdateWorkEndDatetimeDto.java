package jp.cloudcasting.bijin.portal.dto.model;

import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 支払い明細 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class UpdateWorkEndDatetimeDto {
    private long id;
    private byte jobType;
    private Date workEndDatetime;

    public UpdateWorkEndDatetimeDto(Subscriber subscriber) {
        this(
                subscriber.getJob().getId(),
                subscriber.getJob().getJobType(),
                subscriber.getWorkEndDatetime()
        );
    }

    public UpdateWorkEndDatetimeDto(Offer offer) {
        this(
                offer.getJob().getId(),
                offer.getJob().getJobType(),
                offer.getWorkEndDatetime()
        );
    }
}
