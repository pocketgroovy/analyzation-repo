package jp.cloudcasting.bijin.portal.dto;

import java.sql.Date;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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
public class TalentLimitDto {
    private Long userId;
    private String talentToken;
    private long userByOrganizerId;
    private String image1;
    private String occupation;
    private Date birthdate;
    private String profile;
    private Long version;
    private String name;
    List<GenretagDto> genretags;
    
    public TalentLimitDto(Model talent) {
             this(
            	   talent.getUserId(), 
            	   BigIntObfuscator.obfuscate(talent.getUserId()),
            	   talent.getUserByOrganizerId().getId(),
            	   talent.getBmsImageHash1(), 
            	   talent.getOccupation(),
            	   talent.getBirthdate(),
            	   talent.getProfile(),
            	   talent.getUser().getVersion(),
            	   talent.getUser().getName(),
                   talent.getUser().getUsergenretags() == null ? Collections.emptyList() : talent.getUser().getUsergenretags().stream().filter( usergenretag -> {
                       return usergenretag.getUserid() == talent.getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
               }
               ).map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList())
             );
    }
}