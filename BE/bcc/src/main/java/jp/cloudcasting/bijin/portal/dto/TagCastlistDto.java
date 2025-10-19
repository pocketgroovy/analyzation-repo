package jp.cloudcasting.bijin.portal.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.cloudcasting.bijin.common.entity.TagCastlist;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * TagCastlist DTO
 */
@Data
@AllArgsConstructor
@ToString
public class TagCastlistDto {

    private long id;
    private long tagId;
    private String urlCode;
    private String name;
    private String castgenreImage;
    private String headerImage;
    private String ogImage;
    private String caption;
    private String title;
    private String description;
    private Long rank;
    private Date postingStartDate;
    private Date postingEndDate;
    private byte available;
    private byte deleteFlag;

    public TagCastlistDto(){}

    public TagCastlistDto(TagCastlist castlist) {
        this(
                castlist.getId(),
                castlist.getTagId(),
                castlist.getUrlCode(),
                castlist.getName(),
                castlist.getCastgenreImage(),
                castlist.getHeaderImage(),
                castlist.getOgImage(),
                castlist.getCaption(),
                castlist.getTitle(),
                castlist.getDescription(),
                castlist.getRank(),
                castlist.getPostingStartDate(),
                castlist.getPostingEndDate(),
                castlist.getAvailable(),
                castlist.getDeleteFlag()
        );
    }
}
