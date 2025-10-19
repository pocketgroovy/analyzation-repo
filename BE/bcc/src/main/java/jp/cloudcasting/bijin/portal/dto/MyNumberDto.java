package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.MyNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.Iterator;
import java.util.Set;

/**
 * 代理店 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class MyNumberDto {
	private Long id;
    private String name;
    private String profileCode;
    private String image1;
    private String image2;
    private String image3;
    private String image4;
    private Timestamp created;

    public MyNumberDto(MyNumber object) {
        this(
        		object.getId(),
        		object.getName(),
        		object.getProfileCode(),
        		object.getImage1(),
                object.getImage2(),
                object.getImage3(),
                object.getImage4(),
        		object.getCreated()
        );
    }
}