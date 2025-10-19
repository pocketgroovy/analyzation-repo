package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ClientRegisterAlertDto {
    private Long id;
    private String name;
    private String staffName;
    private String email;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
}
