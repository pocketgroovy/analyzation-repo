package jp.cloudcasting.bijin.common.repository.calculator.sns;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.Sns;
import jp.cloudcasting.bijin.portal.dto.calculator.sns.SnsInfoCalculator;
import jp.cloudcasting.bijin.portal.dto.calculator.sns.SnsInfoModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SnsInfoImpl implements SnsInfoRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final String SQL_GET_SNS_INFO_MODEL_BY_PROFILE_CODE =
            "select m.birthdate                        as birthdate,\n" +
                    "       s.twitter_account_name             as twitter_name,\n" +
                    "       m.twitter_follower_count           as twitter_follower,\n" +
                    "       m.instagram_account                as instagram_name,\n" +
                    "       m.instagram_follower_count         as instagram_follower,\n" +
                    "       s.youtube_channel_url              as youtube_name,\n" +
                    "       s.youtube_channel_registered_count as youtube_follower,\n" +
                    "       s.tiktok_user_id as tiktok_name,\n" +
                    "       s.tiktok_follower_count as tiktok_follower\n" +
                    "from model m\n" +
                    "         left join sns s on m.user_id = s.model_id\n" +
                    "where m.profile_code = :profileCode";

    private static final String SQL_SNS_CALCULATOR_BY_WIKI_ID_AND_PROFILE_CODE =
            "select w.twitter_follow         as twitter_follower,\n" +
                    "       w.insta_follow           as instagram_follower,\n" +
                    "       w.youtube_follow         as youtube_follower,\n" +
                    "       s.youtube_avg_play_count as youtube_avg_play_count,\n" +
                    "       s.twitter_eng_rate       as twitter_eng_rate,\n" +
                    "       s.instagram_eng_rate     as instagram_eng_rate,\n" +
                    "       w.tiktok_follow as tiktok_follower,\n" +
                    "       s.tiktok_eng_rate as tiktok_eng_rate\n" +
                    "from wiki_cast_information w\n" +
                    "         left join model m on w.profile_code = m.profile_code\n" +
                    "         left join sns s on m.user_id = s.model_id\n" +
                    "where w.id = :wikiId\n" +
                    "  and m.profile_code = :profileCode";

    @Override
    public SnsInfoModel getSnsInfoByProfileCode(String profileCode) {

        ImmutableMap.Builder<String, Object> BUILDER = new ImmutableMap.Builder<>();
        BUILDER.put("profileCode", profileCode);

        try {
            return jdbcTemplate.queryForObject(
                    SQL_GET_SNS_INFO_MODEL_BY_PROFILE_CODE,
                    BUILDER.build(),
                    new BeanPropertyRowMapper<>(SnsInfoModel.class)
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public SnsInfoCalculator getSnsCalculatorSnsByWikiIdAndProfileCode(Long wikiId, String profileCode) {

        ImmutableMap.Builder<String, Object> BUILDER = new ImmutableMap.Builder<>();
        BUILDER.put("wikiId", wikiId);
        BUILDER.put("profileCode", profileCode);

        try {
            return jdbcTemplate.queryForObject(
                    SQL_SNS_CALCULATOR_BY_WIKI_ID_AND_PROFILE_CODE,
                    BUILDER.build(),
                    new BeanPropertyRowMapper<>(SnsInfoCalculator.class)
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }

    }

}
