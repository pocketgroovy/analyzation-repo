package jp.cloudcasting.bijin.common.repository.calculator.score;

import jp.cloudcasting.bijin.portal.model.calculator.object.CastRank;

public interface CastScoresRepository {


    Long getAgeScores(long age);

    Long getGGCountScores(long id);

    Long getWikiSizeScores(long id);

    Long getViewWikiScores(long id);

    Long getPageEditScores(long id);

    Long getMaxFollowScores(long id);

    Long getGenreScores(long id);

    String getCastRank(long scores);

    CastRank getInfoByRankName(String nameRank);


}
