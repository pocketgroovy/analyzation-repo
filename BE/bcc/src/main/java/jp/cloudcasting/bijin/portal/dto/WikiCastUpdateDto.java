package jp.cloudcasting.bijin.portal.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class WikiCastUpdateDto {
    private Long id;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd")
    private Date birthDate;
    private Long genreId;
    private String twitterLabel;
    private String instaLabel;
    private String youtubeLabel;
    private String tiktokLabel;
    private Long instagramFollowerCount;
    private Long twitterFollower;
    private Long youtubeFollower;
    private Long tiktokFollower;
}
