package jp.cloudcasting.bijin.portal.dto;

import java.sql.Date;
import java.sql.Timestamp;

import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * タレント者 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class TalentPostDto {
    private Long userId;
    private String talentToken;
    private long userByOrganizerId;
    private String image1;
    private String image2;
    private String image3;
    private String image4;
    private Byte genre;
    private String instagramAccount;
    private Integer twitterFollowerCount;
    private Integer instagramFollowerCount;
    private Byte reach;
    private String occupation;
    private Date birthdate;
    private String roots;
    private String blogUrl;
    private String twitterUrl;
    private String instagramUrl;
    private String profile;
    private Long version;
    private String name;
    private String kana;
    private String password;    
    private String email; 
    private Byte typeId;
    private Timestamp lastLogin;
    private Byte userStatus;
    private String token;
    private Timestamp created;
    private Integer price;
    private Integer height;
    
    
    public TalentPostDto(Model talent) {
             this(
            	   talent.getUserId(), 
            	   BigIntObfuscator.obfuscate(talent.getUserId()),
            	   talent.getUserByOrganizerId().getId(),
            	   talent.getBmsImageHash1(), 
            	   talent.getImage2(), 
            	   talent.getImage3(), 
            	   talent.getImage4(), 
            	   talent.getGenre(), 
            	   talent.getInstagramAccount(), 
            	   talent.getTwitterFollowerCount(), 
            	   talent.getInstagramFollowerCount(), 
            	   talent.getReach(), 
            	   talent.getOccupation(),
            	   talent.getBirthdate(),
            	   talent.getRoots(),
            	   talent.getBlogUrl(),
            	   talent.getTwitterUrl(),
            	   talent.getInstagramUrl(),
            	   talent.getProfile(),
            	   talent.getUser().getVersion(),
            	   talent.getUser().getName(),
            	   talent.getUser().getKana(),
            	   talent.getUser().getPassword(),
            	   talent.getUser().getEmail(),
            	   talent.getUser().getTypeId(),
            	   talent.getUser().getLastLogin(),
            	   talent.getUser().getUserStatus(),
            	   talent.getUser().getToken(),
            	   talent.getUser().getCreated(),
            	   talent.getPrice(),
            	   Integer.valueOf(talent.getHeight())
             );
    }
}