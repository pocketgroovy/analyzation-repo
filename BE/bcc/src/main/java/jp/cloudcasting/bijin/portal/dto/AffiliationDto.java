package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;

import jp.cloudcasting.bijin.common.entity.Genretag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AffiliationDto {
    private String name;
    private String agencyCode;
    private Long organizerId;
    private byte typeId;
}