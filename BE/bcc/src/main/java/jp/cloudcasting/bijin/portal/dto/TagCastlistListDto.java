package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import jp.cloudcasting.bijin.common.entity.TagCastlist;
import jp.cloudcasting.bijin.common.entity.Genretag;
import jp.cloudcasting.bijin.portal.Constants;


/**
 * TagCastlistList DTO
 */
@Data
@AllArgsConstructor
@ToString
public class TagCastlistListDto {

    private long id;
    private long tagId;
    private String genreTagName;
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
    private Date createdAt;

    public TagCastlistListDto(TagCastlist castlist) {
        this(
                castlist.getId(),
                castlist.getTagId(),
                castlist.getGenretag().getName(),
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
                castlist.getDeleteFlag(),
                castlist.getCreatedAt()
        );
    }
}
