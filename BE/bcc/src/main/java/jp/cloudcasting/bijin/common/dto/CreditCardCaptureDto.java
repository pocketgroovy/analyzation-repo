package jp.cloudcasting.bijin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardCaptureDto {
    private Long orderId;
    private LocalDate salesDate;
}