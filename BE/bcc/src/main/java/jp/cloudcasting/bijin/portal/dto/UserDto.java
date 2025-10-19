package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;

import jp.cloudcasting.bijin.common.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * ユーザー者 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class UserDto {
    private long id;
    private long version;
    private String name;
    private String kana;
    private String password;
    private String email;
    private byte typeId;
    private Date lastLogin;
    private byte userStatus;
    private String token;
    private Date created;    
    
    public UserDto(User user) {
             this(
            	   user.getId(), 
            	   user.getVersion(), 
            	   user.getName(), 
            	   user.getKana(), 
            	   user.getPassword(),             	   
            	   user.getEmail(),
            	   user.getTypeId(),
            	   user.getLastLogin(),
            	   user.getUserStatus(),
            	   user.getToken(),
            	   user.getCreated()
             );
    }
}