package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import jp.cloudcasting.bijin.portal.dto.SettlementOrderDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.Valid;

/**
 * 案件登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateSettlementOrderForm extends RecordForm<SettlementOrder, SettlementOrderDto> {
    
    public CreateSettlementOrderForm() {
        super(SettlementOrder.class, SettlementOrderDto.class);
    }

    @Valid
    CreditCardForm credit;
    
    Long jobId;
    
    Long offerId;

//    Long
    
}
