package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Skill;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.hashids.Hashids;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * Skill DTO
 */
@Data
@AllArgsConstructor
@ToString
public class SkillDto {

    private long id;
    private String encId;
    private long userId;
    private String profileCode;
    private Long skillGenreId;
    private String title;
    private Long referencePrice;
    private String period;
    private String detail;
    private String achivementUrl;
    private String caution;
    private Byte pin;

    public SkillDto(){}

    public SkillDto(Skill entity) {
        this(
            entity.getId(),
            encodeIds(entity.getId()),
            entity.getUserId(),
            entity.getProfileCode(),
            entity.getSkillGenreId(),
            entity.getTitle(),
            entity.getReferencePrice(),
            entity.getPeriod(),
            entity.getDetail(),
            entity.getAchivementUrl(),
            entity.getCaution(),
            entity.getPin()
        );
    }

    /**
     * IDエンコード
     * @param encodeIds
     * @return
     */
    private static String encodeIds(long id) {
        Hashids hashids = new Hashids("SKD000", 8);
        String hash = hashids.encode(id);
        return hash;
    }

}
