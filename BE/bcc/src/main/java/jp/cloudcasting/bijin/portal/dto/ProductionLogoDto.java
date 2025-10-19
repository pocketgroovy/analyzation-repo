package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class ProductionLogoDto {
    private Long tagCastListId;
    private String urlCode;
    private String castGenreImage;
}
