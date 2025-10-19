package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * クライアント シンプル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientLightDto {

    private long id;
    private Byte typeId;
    private String name;
    private String allianceName;
    private Long agencyId;
    private String agencyName;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
}
