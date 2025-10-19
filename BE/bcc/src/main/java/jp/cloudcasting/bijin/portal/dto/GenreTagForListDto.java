package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Genretag;
import jp.cloudcasting.bijin.common.entity.Usergenretag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.List;

/**
 * ジャンルタグDTO
 */
@Data
@AllArgsConstructor
@ToString
public class GenreTagForListDto{
    private Long id;
    private String name;

    public GenreTagForListDto(Genretag genretag) {
        this(
                genretag.getId(),
                genretag.getName()

        );
    }
}