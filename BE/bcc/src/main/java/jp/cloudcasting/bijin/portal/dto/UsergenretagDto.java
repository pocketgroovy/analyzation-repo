package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.Date;

import jp.cloudcasting.bijin.common.entity.Genretag;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.Usergenretag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * ユーザジャンルタグDTO
 */
@Data
@AllArgsConstructor
@ToString
public class UsergenretagDto {
	private Long userid;
    private Long genretagId;
    private byte status;
    private Long updtusr;
    private Timestamp upddate;

    public UsergenretagDto(Usergenretag usergenretag) {
        this(
            usergenretag.getUser() != null ? usergenretag.getUser().getId() : null,
        	usergenretag.getGenretag() != null ? usergenretag.getGenretag().getId() : null,
        	usergenretag.getStatus(), 
        	usergenretag.getUpdateUser(),
        	usergenretag.getUpddate()
        );
    }

}