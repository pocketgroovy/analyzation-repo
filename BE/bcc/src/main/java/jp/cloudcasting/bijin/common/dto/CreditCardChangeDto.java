package jp.cloudcasting.bijin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardChangeDto {
    private Long amount;
    private Long orderId;
}
