package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.WikiCastInformation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class WikiCastInformationDto {

    private Long id;
    private String genre;
    private Long genreId;
    private String wikiLink;
    private Long pageSize;
    private Long viewPage;
    private Long pageEdit;
    private Date birthDate;
    private String twitterLink;
    private String instaLink;
    private String youtubeLink;
    private Long twitterFollow;
    private Long instaFollow;
    private Long youtubeFollow;
    private String twitterLabel;
    private String instaLabel;
    private String youtubeLabel;

    private Date created;

    public WikiCastInformationDto(WikiCastInformation wikiCastInformation) {
        this.id = wikiCastInformation.getId();
        this.genre = wikiCastInformation.getGenre();
        this.genreId = wikiCastInformation.getGenreId();
        this.wikiLink = wikiCastInformation.getWikiLink();
        this.pageSize = wikiCastInformation.getPageSize();
        this.viewPage = wikiCastInformation.getViewPage();
        this.pageEdit = wikiCastInformation.getPageEdit();
        this.birthDate = wikiCastInformation.getBirthDate();
        this.twitterLink = wikiCastInformation.getTwitterLink();
        this.instaLink = wikiCastInformation.getInstaLink();
        this.youtubeLink = wikiCastInformation.getYoutubeLink();
        this.twitterFollow = wikiCastInformation.getTwitterFollow();
        this.instaFollow = wikiCastInformation.getInstaFollow();
        this.youtubeFollow = wikiCastInformation.getYoutubeFollow();
        this.twitterLabel = wikiCastInformation.getTwitterLabel();
        this.instaLabel = wikiCastInformation.getInstaLabel();
        this.youtubeLabel = wikiCastInformation.getYoutubeLabel();
    }
}
