package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.ClientSimple;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * クライアント シンプル
 * DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientSimpleDto {

    private long id;
    private String token;
    private String name;
    private String url;
    private byte userStatus;
    private String icon;
    private String email;

    public ClientSimpleDto(ClientSimple client) {
    		this(
    				client.getId(),
    				client.getToken(),
    				client.getName(),
    				client.getUrl(),
    				client.getUserStatus(),
    				client.getIcon(),
                    client.getEmail()
    				);
    }
    				
 }
