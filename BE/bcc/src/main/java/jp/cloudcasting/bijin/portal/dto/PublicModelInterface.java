package jp.cloudcasting.bijin.portal.dto;

import java.util.List;
import java.sql.Date;

public interface PublicModelInterface {

    long getUserId();
    String getProfileCode();
    String getName();
    String getBmsImageHash1();
    String getImage2();
    String getImage3();
    String getImage4();
    String getYoutubeUrl();
    String getCatchCopy();
    String getMyAppeal();
    String getExperience();
    byte getCurrentPrefecturesId();
    Byte getPrefectureId();
    String getGender();
    Date getBirthdate();
    List<Long> getCastGenreIdList();

}
