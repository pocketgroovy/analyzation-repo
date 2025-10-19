package jp.cloudcasting.bijin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardAuthDto {
    private String token;
    private Integer amount;
    private Long orderId;
}