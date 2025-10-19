package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotNull;

@Data
@ToString
public class SendRecommendForm {
    @NotNull
    private Integer reasonSendingProposal;
    private String detailedReason;
}
