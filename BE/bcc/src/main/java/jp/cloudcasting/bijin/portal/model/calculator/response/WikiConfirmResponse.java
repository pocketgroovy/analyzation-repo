package jp.cloudcasting.bijin.portal.model.calculator.response;

import jp.cloudcasting.bijin.common.entity.WikiCastInformation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WikiConfirmResponse {
    private Long wkId;
    private Long ggId;
    private String searchKey;
    private Date birthDate;
    private String profileCode;
    private String twitterLabel;
    private String instagramLabel;
    private String youtubeLabel;
    private String tiktokLabel;
    private Long twitterFollower;
    private Long instagramFollower;
    private Long youtubeFollower;
    private Long tiktokFollower;
    private Long genreId;
    private String genreName;
    private String wikiLink;
    private String twitterLink;
    private String instagramLink;
    private String youtubeLink;
    private String tiktokLink;
    private String sessionId;

    public WikiConfirmResponse(WikiCastInformation wikiCastInformation, String searchKey) {
        this.wkId = wikiCastInformation.getId();
        this.ggId = wikiCastInformation.getGgId();
        this.birthDate = wikiCastInformation.getBirthDate();
        this.profileCode = wikiCastInformation.getProfileCode();
        this.twitterLabel = wikiCastInformation.getTwitterLabel();
        this.instagramLabel = wikiCastInformation.getInstaLabel();
        this.youtubeLabel = wikiCastInformation.getYoutubeLabel();
        this.tiktokLabel = wikiCastInformation.getTiktokLabel();
        this.twitterFollower = wikiCastInformation.getTwitterFollow();
        this.instagramFollower = wikiCastInformation.getInstaFollow();
        this.youtubeFollower = wikiCastInformation.getYoutubeFollow();
        this.tiktokFollower = wikiCastInformation.getTiktokFollow();
        this.genreId = wikiCastInformation.getGenreId();
        this.genreName = wikiCastInformation.getGenre();
        this.wikiLink = wikiCastInformation.getWikiLink();
        this.twitterLink = wikiCastInformation.getTwitterLink();
        this.instagramLink = wikiCastInformation.getInstaLink();
        this.youtubeLink = wikiCastInformation.getYoutubeLink();
        this.tiktokLink =  wikiCastInformation.getTiktokLink();
        this.searchKey = searchKey;
    }
}
