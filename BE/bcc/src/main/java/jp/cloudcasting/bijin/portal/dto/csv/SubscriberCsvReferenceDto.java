package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.SubscriberCsv;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;


@Data
@AllArgsConstructor
@ToString
public class SubscriberCsvReferenceDto {

    private Long id;
    private Long jobId;
    private String profileCode;
    private byte subscriberStatus;

    public SubscriberCsvReferenceDto(SubscriberCsv subscriber) {
        this(
                subscriber.getId(),
                subscriber.getJobId(),
                subscriber.getProfileCode(),
                subscriber.getSubscriberStatus()
        );
    }

}
