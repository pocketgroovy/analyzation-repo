package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;

import jp.cloudcasting.bijin.common.entity.Genretag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * ジャンルタグDTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class GenretagDto {
    private Long id;
    private String name;
    private String mainImg;
    private Byte typeId;
    private byte status;
    private Timestamp regdate;
    private Timestamp upddate;
    private Integer displayAreaPublic;
    private Integer displayAreaCastManagement;
    private Integer displayAreaCandidateList;
    private Integer displayAreaSearch;
    private Byte negativeFlag;

    public GenretagDto(Genretag genretag) {
        this(
        	genretag.getId(),
        	genretag.getName(),
        	genretag.getMainImg(),
            genretag.getTypeId(),
        	genretag.getStatus(), 
        	genretag.getRegdate(),
        	genretag.getUpddate(),
            genretag.getDisplayAreaPublic(),
            genretag.getDisplayAreaCastManagement(),
            genretag.getDisplayAreaCandidateList(),
            genretag.getDisplayAreaSearch(),
            genretag.getNegativeFlag()
        );
    }
    
}