package jp.cloudcasting.bijin.common.repository.calculator.score;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.calculator.score.CastScoresRepository;
import jp.cloudcasting.bijin.portal.model.calculator.object.CastRank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;

@Repository
public class CastScoresRepositoryImpl implements CastScoresRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private final String AGE_SCORES = "select scores from age_scores where age = (select max(age) from age_scores where age <= :age)";

    private final String GG_COUNT_SCORES = "select scores from google_search_count_scores where search_count = (select max(search_count) from google_search_count_scores where search_count <= (select search_count from google_search_cast where id = :id))";

    private final String WIKI_SIZE_SCORES = "select scores from page_wiki_length_scores where page_length = (select max(page_length) from page_wiki_length_scores where page_length <= (select page_size from wiki_cast_information where id = :id))";

    private final String VIEW_WIKI_SCORES = "select scores from view_page_scores where view_page_count = (select max(view_page_count) from view_page_scores where view_page_count <= (select view_page from wiki_cast_information where id = :id))";

    private final String PAGE_EDIT_SCORES = "select scores from page_edit_scores where page_edit_count = (select max(page_edit_count) from page_edit_scores where page_edit_count <= (select page_edit_count from wiki_cast_information where id = :id))";

    private final String MAX_FOLLOW_SCORES = "select scores from follow_sns_scores where follow_count = ( select max(follow_count) from follow_sns_scores where follow_count <=( SELECT GREATEST(coalesce(insta_follow,0), coalesce(twitter_follow, 0), coalesce(youtube_follow, 0)) as 'maxfollow' FROM wiki_cast_information where id = :id))";

    private final String CAST_RANK = "select cr.rank from cast_rank cr where cr.scores = ( select max(scores) from cast_rank where scores <= :scores )";

    private final String GENRE_SCORES = "select scores from genre_scores where id = :id";

    private static final String SQL_GET_INFO_CAST_RANK_BY_RANK_NAME = "select * from cast_rank cr where cr.rank = :rankName";

    @Override
    public Long getAgeScores(long age) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        AGE_SCORES,
                        Collections.singletonMap("age", age),
                        Long.class
                )
        );
    }

    @Override
    public Long getGGCountScores(long id) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        GG_COUNT_SCORES,
                        Collections.singletonMap("id", id),
                        Long.class
                )
        );
    }

    @Override
    public Long getWikiSizeScores(long id) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        WIKI_SIZE_SCORES,
                        Collections.singletonMap("id", id),
                        Long.class
                )
        );
    }

    @Override
    public Long getViewWikiScores(long id) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        VIEW_WIKI_SCORES,
                        Collections.singletonMap("id", id),
                        Long.class
                )
        );
    }

    @Override
    public Long getPageEditScores(long id) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        PAGE_EDIT_SCORES,
                        Collections.singletonMap("id", id),
                        Long.class
                )
        );
    }

    @Override
    public Long getMaxFollowScores(long id) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        MAX_FOLLOW_SCORES,
                        Collections.singletonMap("id", id),
                        Long.class
                )
        );
    }

    @Override
    public Long getGenreScores(long id) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        GENRE_SCORES,
                        Collections.singletonMap("id", id),
                        Long.class
                )
        );
    }

    @Override
    public String getCastRank(long scores) {
        return DataAccessUtils.singleResult(
                jdbcTemplate.queryForList(
                        CAST_RANK,
                        Collections.singletonMap("scores", scores),
                        String.class
                )
        );
    }

    @Override
    public CastRank getInfoByRankName(String rankName) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        builder.put("rankName", rankName);

        try {
            return jdbcTemplate.queryForObject(
                    SQL_GET_INFO_CAST_RANK_BY_RANK_NAME,
                    builder.build(),
                    (rs, rowNum) -> {
                        return new CastRank(
                                rs.getLong("id"),
                                rs.getString("rank"),
                                rs.getDouble("scores"),
                                rs.getInt("estimated_salary_below"),
                                rs.getInt("estimated_salary_above"),
                                rs.getInt("travel_expense"),
                                rs.getDouble("use_image_to_promote_event"),
                                rs.getDouble("follower")
                        );
                    }
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
