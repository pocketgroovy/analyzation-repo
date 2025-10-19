package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.List;

import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.HiraGanaAndKatakanaUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;


@Data
@AllArgsConstructor
@ToString
public class ProductionForCastListDto {


    private String name;
    private String kana;
    private String description;
    private String castgenreImage;
    private String urlCode;
    private long castListId;
    private int lineNum;

    public ProductionForCastListDto(String name, String kana, String description, String castgenreImage, String urlCode, long castListId) {
        this.name = name;
        this.kana = kana;
        this.description = description;
        this.castgenreImage = castgenreImage;
        this.urlCode = urlCode;
        this.castListId = castListId;
        this.lineNum = (kana != null && kana != "") ? HiraGanaAndKatakanaUtil.getLineNum(kana.substring(0, 1)) : 0;
    }
}
