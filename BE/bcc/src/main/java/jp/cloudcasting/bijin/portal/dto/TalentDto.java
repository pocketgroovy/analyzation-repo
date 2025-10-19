package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.CastGenreRelation;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * タレント者 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class TalentDto {
    private Long userId;
    private String talentToken;
    private long userByOrganizerId;
    private String bmsImageHash1;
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
    private byte typeId;
    private Integer price;
    private Integer height;
    private Integer averageResponseTime;
    private byte averageEvaluation;
    private int appointments;
    private String profileCode;
    private byte currentPrefecturesId;
    private String catchCopy;
    private String modelPrice;
    private String influencerPrice;
    private String talentPrice;
    private String  twitterName;
    List<GenretagDto> genretags;
    private List<CastGenreRelation> castGenreList;
    private Long organizerId;

    public TalentDto(Model talent) {
             this(
            	   talent.getUserId(),
            	   BigIntObfuscator.obfuscate(talent.getUserId()),
            	   talent.getUserByOrganizerId() != null ? talent.getUserByOrganizerId().getId() : 0,
                   talent.getBmsImageHash1(),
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
            	   talent.getUser().getTypeId(),
            	   talent.getPrice(),
            	   Integer.valueOf(talent.getHeight()),
                   talent.getAverageResponseTime(),
                   talent.getAverageEvaluation(),
                   talent.getAppointments(),
                   talent.getProfileCode(),
                   talent.getCurrentPrefecturesId(),
                   talent.getCatchCopy(),
            	   talent.getModelPrice(),
            	   talent.getInfluencerPrice(),
            	   talent.getTalentPrice(),
                   talent.getSns() != null ? talent.getSns().getTwitterAccountName() : null,
            	   talent.getUser().getUsergenretags() == null ? Collections.emptyList() : talent.getUser().getUsergenretags().stream().filter( usergenretag -> {
                       return usergenretag.getUserid() == talent.getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
                   })
                   .map(usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList()),
                   talent.getCastGenreList(),
                   talent.getOrganizerId()
             );
    }
}