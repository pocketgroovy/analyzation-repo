package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;
import org.apache.commons.lang3.StringUtils;
import jp.cloudcasting.bijin.common.entity.AllianceGenreTag;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Data
@AllArgsConstructor
@ToString
public class AllianceGenreTagDto {

    private long id;
    private long alliance_id;
    private long tag_id;
    private Date created;

    public AllianceGenreTagDto() {};
    public AllianceGenreTagDto(AllianceGenreTag allianceGenreTag) {
        this(
                allianceGenreTag.getId(), 
                allianceGenreTag.getAllianceId(), 
                allianceGenreTag.getTagId(),
                allianceGenreTag.getCreated()
            );
    }
}
