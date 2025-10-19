package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SendRecommendDto {
    private Integer reasonSendingProposal;
    private String detailedReason;
}
