package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.ModelLimitDtoRepository;
import jp.cloudcasting.bijin.common.repository.ProductionLogoRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ModelLimitDto;
import jp.cloudcasting.bijin.portal.dto.ModelSearchParamDto;
import jp.cloudcasting.bijin.portal.dto.ProductionLogoDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseUpdateInformationDto;
import jp.cloudcasting.bijin.portal.helper.enterprise.EnterpriseUpdateInformationHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class ModelLimitDtoRepositoryImpl implements ModelLimitDtoRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    ProductionLogoRepository productionLogoRepository;

    //ベースSQL（カウント選択句）
    private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

    private static final String SQL_CAST_GENRE_RELATION_BASE = "SELECT genre_id FROM cast_genre_relation WHERE model_id = :modelId ";

    private static final String SQL_WHERE_BASE = " WHERE u.user_status = 1 ";

    private static final String SQL_WHERE_ALLIANCE = " AND m.user_id in (select ugt.user_id from user_genre_tag ugt inner join alliance_genre_tag agt on ugt.tag_id = agt.tag_id inner join alliance a on agt.alliance_id = a.id where a.status = 1 and ugt.status = 1 and a.subdomain = :subDomain) ";

    private static final String SQL_WHERE_CLIENT = " AND m.is_open_profile = 1 ";

    @Override
    public Page<ModelLimitDto> findByList(ModelSearchParamDto modelSearchParam, List<Integer> prefectureIdList, String agencyCode, Pageable pageable, boolean isAlliancePage, String subDomain, Integer showCastOpenProfileFlg){

        Integer count = jdbcTemplate.queryForObject(
                createPreLoginCastSearchSql(modelSearchParam, prefectureIdList, -1, -1, true, agencyCode, isAlliancePage, showCastOpenProfileFlg),
                getPreLoginSearchParameter(modelSearchParam, agencyCode, null, -1, -1, subDomain),
                Integer.class);

        List<ModelLimitDto> dtoList = jdbcTemplate.query(
                createPreLoginCastSearchSql(modelSearchParam, prefectureIdList, (int) pageable.getOffset(), pageable.getPageSize(), false, agencyCode, isAlliancePage, showCastOpenProfileFlg),
                getPreLoginSearchParameter(modelSearchParam, agencyCode, null, (int) pageable.getOffset(), pageable.getPageSize(), subDomain),
            (rs, rowNum1) -> {
                Long organizerId = rs.getLong("organizer_id");
                ProductionLogoDto logo = null;

                if (organizerId != null && organizerId > 0) {
                    logo = productionLogoRepository.findProductionLogoByOrganizerId(organizerId);
                }

                ModelLimitDto model = new ModelLimitDto(
                    rs.getLong("u.id"),
                    rs.getString("u.name"),
                    rs.getString("m.profile_code"),
                    rs.getString("m.bms_image_hash1"),
                    rs.getDate("m.birthdate"),
                    rs.getByte("m.current_prefectures_id"),
                    rs.getShort("m.height"),
                    rs.getString("m.catch_copy"),
                    jdbcTemplate.query(
                            SQL_CAST_GENRE_RELATION_BASE,
                            ImmutableMap.of("modelId", rs.getLong("u.id")),
                            (rs2, rowNum2) -> {
                                return rs2.getLong("genre_id");
                            }
                    ),
                    null,
                    rs.getString("m.my_appeal"),
                    rs.getString("m.gender"),
                    logo,
                    rs.getByte("m.prefecture_id"),
                    rs.getString("m.country"),
                    rs.getString("s.twitter_account_name"),
                    rs.getInt("m.twitter_follower_count"),
                    Crypto.decrypt(rs.getString("m.instagram_account")),
                    rs.getInt("m.instagram_follower_count"),
                    rs.getString("s.youtube_channel_url"),
                    rs.getInt("s.youtube_channel_registered_count"),
                    rs.getString("s.tiktok_user_id"),
                    rs.getInt("s.tiktok_follower_count"),
                    rs.getString("extend_website_url"),
                    rs.getString("extend_website_follower_count")
                    );
                return model;
            });
        return new PageImpl<>(dtoList, pageable, count);

    }

    @Override
    public int getCount(ModelSearchParamDto modelSearchParam, List<Integer> prefectureIdList, String agencyCode, boolean isAlliancePage, String subDomain, Integer showCastOpenProfileFlg) {

        Integer count = jdbcTemplate.queryForObject(
                createPreLoginCastSearchSql(modelSearchParam, prefectureIdList,-1, -1, true, agencyCode, isAlliancePage, showCastOpenProfileFlg),
                getPreLoginSearchParameter(modelSearchParam, agencyCode, null, -1, -1, subDomain),
                Integer.class);
        if (count == null) {
            count = 0;
        }
        return count.intValue();
    }

    private String createUserSearchSqlTagIdAlliance(
            List<Long> tags,
            boolean isCount,
            Byte searchMethod
    ) {

        StringBuilder sql = new StringBuilder("select * from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ");

        if (isCount) {
            sql.append("select count(1) from( select u.id from user u left join user_genre_tag ug on u.id = ug.user_id join genre_tag tg on ug.tag_id = tg.id where ");
        }

        if (tags.size() > 0) {
            sql.append("(");
            for (int i = 0; i < tags.size(); i++) {
                if (i > 0) {
                    sql.append(" OR ");
                }
                sql.append(" tg.id = ").append(tags.get(i)).append(" ");
            }
            sql.append(") AND ");
        }

        sql.append("ug.status = 1 group by u.id having ");

        // AND検索の場合は、指定タグ数と同等genre_tag数があること
        if (searchMethod == 1) {
            sql.append("count(1) >= 1");
        } else {
            sql.append("count(1) >= ").append(tags.size());
        }

        if (isCount) {
            sql.append(") count");
        }

        return sql.toString();
    }

    /**
     * 条件検索SQL作成(ログイン前キャスト検索用)
     * @return SQL
     */
    private String createPreLoginCastSearchSql(
            ModelSearchParamDto modelSearchParam,
            List<Integer> prefectureIdList,
            int startLimit,
            int endLimit,
            boolean isCount,
            String agencyCode,
            boolean isAlliancePage,
            Integer showCastOpenProfileFlg) {

        int minAge = Objects.isNull(modelSearchParam.getMinAge()) ? 0 : modelSearchParam.getMinAge();
        int maxAge = Objects.isNull(modelSearchParam.getMaxAge()) ? 0 : modelSearchParam.getMaxAge();
        int minHeight = Objects.isNull(modelSearchParam.getMinHeight()) ? 0 : modelSearchParam.getMinHeight();
        int maxHeight = Objects.isNull(modelSearchParam.getMaxHeight()) ? 0 : modelSearchParam.getMaxHeight();
        int minInstagramFollower = Objects.isNull(modelSearchParam.getMinInstagramFollower()) ? 0 : modelSearchParam.getMinInstagramFollower();
        int maxInstagramFollower = Objects.isNull(modelSearchParam.getMaxInstagramFollower()) ? 0 : modelSearchParam.getMaxInstagramFollower();
        int minTwitterFollower = Objects.isNull(modelSearchParam.getMinTwitterFollower()) ? 0 : modelSearchParam.getMinTwitterFollower();
        int maxTwitterFollower = Objects.isNull(modelSearchParam.getMaxTwitterFollower()) ? 0 : modelSearchParam.getMaxTwitterFollower();
        int minTiktokFollower = Objects.isNull(modelSearchParam.getMinTiktokFollower()) ? 0 : modelSearchParam.getMinTiktokFollower();
        int maxTiktokFollower = Objects.isNull(modelSearchParam.getMaxTiktokFollower()) ? 0 : modelSearchParam.getMaxTiktokFollower();
        int minYoutubeFollower = Objects.isNull(modelSearchParam.getMinYoutubeFollower()) ? 0 : modelSearchParam.getMinYoutubeFollower();
        int maxYoutubeFollower = Objects.isNull(modelSearchParam.getMaxYoutubeFollower()) ? 0 : modelSearchParam.getMaxYoutubeFollower();

        List<Long> userIds = new ArrayList<>();

        if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
            userIds = jdbcTemplate.query(
                    createUserSearchSqlTagIdAlliance(modelSearchParam.getTags(), false, modelSearchParam.getSearchType()),
                    getPreLoginSearchParameter(modelSearchParam, agencyCode, null, -1, -1, null),
                    (rs, rowNum) -> {
                        return rs.getLong("id");
                    });
        }

        String sql = "SELECT ";

        sql += " u.id, "
                + "u.name, "
                + "m.profile_code, "
                + "m.bms_image_hash1, "
                + "m.birthdate, "
                + "m.current_prefectures_id,"
                + "m.height, "
                + "m.catch_copy, "
                + "m.performance, "
                + "m.my_appeal, "
                + "m.gender, "
                + "m.organizer_id, "
                + "m.prefecture_id, "
                + "m.country, "
                + "s.twitter_account_name, "
                + "m.twitter_follower_count, "
                + "m.instagram_account, "
                + "m.instagram_follower_count, "
                + "s.youtube_channel_url, "
                + "s.youtube_channel_registered_count, "
                + "s.tiktok_user_id, "
                + "s.tiktok_follower_count, "
                + "group_concat(ew.url) as extend_website_url, "
                + "group_concat(ew.follower_count) as extend_website_follower_count ";

        if (isCount) sql = "SELECT COUNT(*) FROM (SELECT u.id ";

        //必要なテーブルをjoin
        sql += "FROM model m "
                + " LEFT JOIN user u ON m.user_id = u.id "
                + " LEFT JOIN sns s ON m.user_id = s.model_id "
                + " LEFT JOIN extend_website ew ON m.user_id = ew.model_id ";

        String castlistSql = "INNER JOIN user_genre_tag ut ON ut.status = 1 AND m.user_id = ut.user_id ";

        if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
            sql += castlistSql;
        }

        //WHERE条件作成
        String where = SQL_WHERE_BASE;

        if (isAlliancePage) {
            where += SQL_WHERE_ALLIANCE;
            if (Objects.nonNull(showCastOpenProfileFlg) && showCastOpenProfileFlg == 0) {
                where += " AND m.is_open_profile = 1 ";
            }
        } else {
            where += SQL_WHERE_CLIENT;
        }

        sql += where;

        String heightSql1 = "( m.height >= :heightMin AND m.height <= :heightMax ) ";
        String heightSql2 = "( m.height >= :heightMin ) ";
        String heightSql3 = "( m.height <= :heightMax ) ";

        String ageSql1 = "((YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin AND (YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ) ";
        String ageSql2 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin ";
        String ageSql3 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ";

        String agencySql = "( m.agency_code = :agencyCode )";
        // String castlistWhere = "( ut.status=1 and ut.tag_id=:tagId )";

        String instagramFollowerCountBetween = "( m.instagram_follower_count >= :instagramFollowerMin AND m.instagram_follower_count <= :instagramFollowerMax ) ";
        String instagramFollowerCountGreaterThan = "( m.instagram_follower_count >= :instagramFollowerMin ) ";
        String instagramFollowerCountLessThan = "( m.instagram_follower_count <= :instagramFollowerMax ) ";

        String twitterFollowerCountBetween = "( m.twitter_follower_count >= :twitterFollowerMin AND m.twitter_follower_count <= :twitterFollowerMax ) ";
        String twitterFollowerCountGreaterThan = "( m.twitter_follower_count >= :twitterFollowerMin ) ";
        String twitterFollowerCountLessThan = "( m.twitter_follower_count <= :twitterFollowerMax ) ";

        String tiktokFollowerCountBetween = "( s.tiktok_follower_count >= :tiktokFollowerMin AND s.tiktok_follower_count <= :tiktokFollowerMax ) ";
        String tiktokFollowerCountGreaterThan = "( s.tiktok_follower_count >= :tiktokFollowerMin ) ";
        String tiktokFollowerCountLessThan = "( s.tiktok_follower_count <= :tiktokFollowerMax ) ";

        String youtubeFollowerCountBetween = "( s.youtube_channel_registered_count >= :youtubeFollowerMin AND s.youtube_channel_registered_count <= :youtubeFollowerMax ) ";
        String youtubeFollowerCountGreaterThan = "( s.youtube_channel_registered_count >= :youtubeFollowerMin ) ";
        String youtubeFollowerCountLessThan = "( s.youtube_channel_registered_count <= :youtubeFollowerMax ) ";

        List<String> whereList = new ArrayList<>();

        if (minHeight != 0 && maxHeight != 0) {
            whereList.add(heightSql1);
        } else {
            if (minHeight != 0) {
                whereList.add(heightSql2);
            }
            if (maxHeight != 0) {
                whereList.add(heightSql3);
            }
        }

        if (minAge != 0 && maxAge != 0) {
            whereList.add(ageSql1);
        } else {
            if (minAge != 0) {
                whereList.add(ageSql2);
            }
            if (maxAge != 0) {
                whereList.add(ageSql3);
            }
        }

        if (minInstagramFollower != 0 && maxInstagramFollower != 0) {
            whereList.add(instagramFollowerCountBetween);
        } else {
            if (minInstagramFollower != 0) {
                whereList.add(instagramFollowerCountGreaterThan);
            }
            if (maxInstagramFollower != 0) {
                whereList.add(instagramFollowerCountLessThan);
            }
        }

        if (minTwitterFollower != 0 && maxTwitterFollower != 0) {
            whereList.add(twitterFollowerCountBetween);
        } else {
            if (minTwitterFollower != 0) {
                whereList.add(twitterFollowerCountGreaterThan);
            }
            if (maxTwitterFollower != 0) {
                whereList.add(twitterFollowerCountLessThan);
            }
        }

        if (minTiktokFollower != 0 && maxTiktokFollower != 0) {
            whereList.add(tiktokFollowerCountBetween);
        } else {
            if (minTiktokFollower != 0) {
                whereList.add(tiktokFollowerCountGreaterThan);
            }
            if (maxTiktokFollower != 0) {
                whereList.add(tiktokFollowerCountLessThan);
            }
        }

        if (minYoutubeFollower != 0 && maxYoutubeFollower != 0) {
            whereList.add(youtubeFollowerCountBetween);
        } else {
            if (minYoutubeFollower != 0) {
                whereList.add(youtubeFollowerCountGreaterThan);
            }
            if (maxYoutubeFollower != 0) {
                whereList.add(youtubeFollowerCountLessThan);
            }
        }

        if (Objects.nonNull(agencyCode)) {
            whereList.add(agencySql);
        }

        // if(tagId != null){
        //     whereList.add(castlistWhere);
        // }

        //性別絞り込み
        if (Objects.nonNull(modelSearchParam.getGenderList()) && modelSearchParam.getGenderList().size() > 0) {
            for (int i = 0; i < modelSearchParam.getGenderList().size(); i++) {
                if (i == 0) {
                    //sql += "AND ( m.gender = '" + genderList.get(i) +"' ";
                    sql += "AND ( m.gender = :gender_" + i + " ";
                } else {
                    //sql += "OR m.gender = '" + genderList.get(i) +"' ";
                    sql += "OR m.gender = :gender_" + i + " ";
                }
            }
            sql += ") ";
        }

        if (prefectureIdList.size() > 0) {
            for (int i = 0; i < prefectureIdList.size(); i++) {
                if (i == 0) {
                    sql += "AND (m.current_prefectures_id = " + prefectureIdList.get(i);
                } else {
                    sql += " OR m.current_prefectures_id = " + prefectureIdList.get(i);
                }
            }
            sql += ") ";
        }

        if (!StringUtils.isBlank(modelSearchParam.getKeyword())) {
            sql += "AND (u.name LIKE :keyword " +
                    "OR m.profile_code LIKE :keyword " +
                    "OR m.performance LIKE :keyword " +
                    "OR m.my_appeal LIKE :keyword " +
                    "OR m.experience LIKE :keyword " +
                    "OR m.catch_copy LIKE :keyword " +
                    "OR s.tiktok_user_id LIKE :keyword " +
                    "OR s.twitter_account_name LIKE :keyword " +
                    "OR CONVERT(\n" +
                    "              AES_DECRYPT(\n" +
                    "                      FROM_BASE64(instagram_account)\n" +
                    "                  , :secretKey\n" +
                    "                  )\n" +
                    "              USING utf8\n" +
                    "          ) like :keyword " +
                    ") ";
        }

        StringBuilder userIdSql = new StringBuilder("(");
        if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
            if (userIds.size() > 0) {
                for (int i = 0; i < userIds.size(); i++) {
                    if (i > 0) {
                        userIdSql.append("OR ");
                    }
                    userIdSql.append("u.id = ").append(userIds.get(i)).append(" ");
                }
                userIdSql.append(") ");
            } else if (Objects.nonNull(modelSearchParam.getTags())) {
                userIdSql.append("u.id = 0)");
            }
            whereList.add(userIdSql.toString());
        }

        if (whereList.size() > 0) {
            for (int i = 0; i < whereList.size(); i++) {
                if (i == 0) {
                    sql += "AND (" + whereList.get(i);
                } else {
                    sql += "AND " + whereList.get(i);
                }
            }
            sql += ") ";
        }

        if (Objects.nonNull(modelSearchParam.getCountryList()) && modelSearchParam.getCountryList().size() > 0) {
            sql += " AND " + getCountryPrefectureSearchSql(modelSearchParam.getCountryList(), modelSearchParam.getCurrentPrefectureList()) + " ";
        }

        if (Objects.nonNull(modelSearchParam.getBornPrefectureList()) && modelSearchParam.getBornPrefectureList().size() > 0) {
            for (int i = 0; i < modelSearchParam.getBornPrefectureList().size(); i++) {
                if (i == 0) {
                    sql += "AND (m.prefecture_id = " + modelSearchParam.getBornPrefectureList().get(i);
                } else {
                    sql += " OR m.prefecture_id = " + modelSearchParam.getBornPrefectureList().get(i);
                }
            }
            sql += ") ";
        }

        if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
            for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
                if (i == 0) {
                    sql += "AND (ut.tag_id = " + ":tagId" + String.valueOf(i) + " ";
                } else {
                    sql += "OR ut.tag_id = " + ":tagId" + String.valueOf(i) + " ";
                }
            }
            sql += ") ";
        }

        if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() == 0 && Objects.nonNull(modelSearchParam.getRegectTag())) {
            sql += "AND m.user_id NOT IN (select user_id from user_genre_tag where status = 1 AND tag_id = " + String.valueOf(modelSearchParam.getRegectTag()) + " ) ";
        }

        sql += "GROUP BY u.id HAVING ";

        // AND検索の場合は、指定タグ数と同等genre_tag数があること
        if (modelSearchParam.getSearchType() == 1) {
            sql += "count(*) >= 1 ";
        } else {
            if (Objects.nonNull(modelSearchParam.getTags())) {
                sql += "count(*) >= " + modelSearchParam.getTags().size() + " ";
            } else {
                sql += "count(*) >= 0 " + " ";
            }
        }

        if (isCount) {
            sql += ") COUNT ";
        }

        if (!isCount) {
            if ("ew.follower_count".equals(modelSearchParam.getSortColumn())) {
                sql += "ORDER BY MAX(" + modelSearchParam.getSortColumn() + ") " + modelSearchParam.getOrder();
            } else {
                sql += "ORDER BY " + modelSearchParam.getSortColumn() + " " + modelSearchParam.getOrder();
            }
            if (!"u.created".equals(modelSearchParam.getSortColumn())) {
                sql += ", u.created desc ";
            }
        }

        if (startLimit > -1 && endLimit > -1) {
            sql += " LIMIT :startLimit, :endLimit ";
        }

        return sql;
    }

    /**
     * Get country and prefecture sql
     * @param countryList list of string countries
     * @param currentPrefectureId list of current prefecture values
     * @return country and prefecture sql where condition
     */
    private String getCountryPrefectureSearchSql(List<String> countryList, List<Long> currentPrefectureId) {
        StringBuilder countrySql = new StringBuilder();
        for (int i = 0; i < countryList.size(); i++) {
            String country = countryList.get(i);
            if (i == 0) {
                countrySql.append("(");
            } else {
                countrySql.append("OR ");
            }
            countrySql.append("m.country = '").append(country).append("' ");
            if (country.equals(Constants.Country.JAPAN) && Objects.nonNull(currentPrefectureId) && currentPrefectureId.size() > 0) {
                StringBuilder currentPrefectureIdSql = new StringBuilder();
                for (int prefectureIndex = 0; prefectureIndex < currentPrefectureId.size(); prefectureIndex++) {
                    if (prefectureIndex == 0) {
                        currentPrefectureIdSql.append("AND (");
                    } else {
                        currentPrefectureIdSql.append("OR ");
                    }
                    currentPrefectureIdSql.append("m.current_prefectures_id = ").append(currentPrefectureId.get(prefectureIndex)).append(" ");
                }
                currentPrefectureIdSql.append(")");
                countrySql.append(currentPrefectureIdSql);
            }
        }
        countrySql.append(") ");
        return countrySql.toString();
    }

    
    @Override
    public Page<ModelLimitDto> findByCastlist(int minAge, int maxAge, int minHeight, int maxHeight, List<String> genderList, List<Integer> prefectureIdList, Long tagId, String order, String sortColumn, Pageable pageable){
        Integer count = jdbcTemplate.queryForObject(
                createSearchSql(minAge, maxAge, minHeight, maxHeight, genderList, prefectureIdList, -1, -1, true, order, sortColumn,null,tagId),
                getSearchParameter(minAge, maxAge, minHeight, maxHeight, genderList,null, tagId, -1, -1),
                Integer.class);

        List<ModelLimitDto> dtoList = jdbcTemplate.query(
                createSearchSql(minAge, maxAge, minHeight, maxHeight, genderList, prefectureIdList, (int) pageable.getOffset(), pageable.getPageSize(), false, order, sortColumn,null,tagId),
                getSearchParameter(minAge, maxAge, minHeight, maxHeight, genderList,null, tagId, (int) pageable.getOffset(), pageable.getPageSize()),
                (rs, rowNum1) -> {
                    return new ModelLimitDto(
                            rs.getLong("u.id"),
                            rs.getString("u.name"),
                            rs.getString("m.profile_code"),
                            rs.getString("m.bms_image_hash1"),
                            rs.getDate("m.birthdate"),
                            rs.getByte("m.current_prefectures_id"),
                            rs.getShort("m.height"),
                            rs.getString("m.catch_copy"),
                            null,
                            rs.getString("m.performance"),
                            rs.getString("m.my_appeal"),
                            rs.getString("m.gender"),
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null
                    );
                });
        return new PageImpl<>(dtoList, pageable, count);
    }

    @Override
    public List<ModelLimitDto> findByTagId(long tagId, int limit) {

        String sql =
                "SELECT " +
                        " u.id, " +
                        "u.name, " +
                        "m.profile_code, " +
                        "m.bms_image_hash1, " +
                        "m.birthdate, " +
                        "m.current_prefectures_id," +
                        "m.height, " +
                        "m.catch_copy, " +
                        "m.performance, " +
                        "m.my_appeal, " +
                        "m.gender " +
                        "FROM " + "" +
                        "model m " +
                        "INNER JOIN user u " +
                        "ON m.user_id = u.id " +
                        "INNER JOIN user_genre_tag ut " +
                        "ON m.user_id= ut.user_id " +
                        "WHERE " +
                        "ut.tag_id = :tagId " +
                        "AND ut.status = 1 " +
                        "AND m.is_open_profile = 1 " +
                        "ORDER BY RAND() " +
                        "LIMIT :limit";

        List<ModelLimitDto> contents = jdbcTemplate.query(
                sql,
                new MapSqlParameterSource().addValue("tagId", tagId).addValue("limit", limit),
                (rs, rowNum) -> {
                    return new ModelLimitDto(
                            rs.getLong("u.id"),
                            rs.getString("u.name"),
                            rs.getString("m.profile_code"),
                            rs.getString("m.bms_image_hash1"),
                            rs.getDate("m.birthdate"),
                            rs.getByte("m.current_prefectures_id"),
                            rs.getShort("m.height"),
                            rs.getString("m.catch_copy"),
                            null,
                            rs.getString("m.performance"),
                            rs.getString("m.my_appeal"),
                            rs.getString("m.gender"),
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null
                    );
                }
        );

        return contents;
    }


    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSql(
            int minAge,
            int maxAge,
            int minHeight,
            int maxHeight,
            List<String> genderList,
            List<Integer> prefectureIdList,
            int startLimit,
            int endLimit,
            boolean isCount,
            String order,
            String sortColumn,
            String agencyCode,
            Long tagId) {
        String sql="SELECT ";

        sql += " u.id, "
                + "u.name, "
                + "m.profile_code, "
                + "m.bms_image_hash1, "
                + "m.birthdate, "
                + "m.current_prefectures_id,"
                + "m.height, "
                + "m.catch_copy, "
                + "m.performance, "
                + "m.my_appeal, "
                + "m.gender ";

        if(isCount)sql = SQL_SELECT_COUNT_BASE_START;

        //必要なテーブルをjoin
        sql += "FROM model m "
                + " LEFT JOIN user u ON m.user_id = u.id "
                + " LEFT JOIN sns s ON m.user_id = s.model_id ";

        String castlistSql = "INNER JOIN user_genre_tag ut ON m.user_id= ut.user_id ";

        if(tagId != null) {
            sql += castlistSql;
        }

        //WHERE条件作成
        String where = " WHERE u.user_status = 1 AND m.is_open_profile = 1 ";

        sql += where;

        String heightSql1 = "( m.height >= :heightMin AND m.height <= :heightMax ) ";
        String heightSql2 = "( m.height >= :heightMin ) ";
        String heightSql3 = "( m.height <= :heightMax ) ";

        String ageSql1 = "((YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin AND (YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ) ";
        String ageSql2 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) >= :ageMin ";
        String ageSql3 = "(YEAR(CURDATE()) - YEAR(m.birthdate)) - (RIGHT(CURDATE(), 5) < RIGHT(m.birthdate, 5)) <= :ageMax ";

        String agencySql = "( m.agency_code = :agencyCode )";
        String castlistWhere = "( ut.status=1 and ut.tag_id=:tagId )";

        List<String> whereList = new ArrayList<>();

        if(minHeight != 0 && maxHeight != 0){
            whereList.add(heightSql1);
        }else{
            if(minHeight != 0){
                whereList.add(heightSql2);
            }
            if(maxHeight != 0){
                whereList.add(heightSql3);
            }
        }

        if(minAge != 0 && maxAge != 0){
            whereList.add(ageSql1);
        }else{
            if(minAge != 0){
                whereList.add(ageSql2);
            }
            if(maxAge != 0){
                whereList.add(ageSql3);
            }
        }

        if(agencyCode != null){
            whereList.add(agencySql);
        }

        if(tagId != null){
            whereList.add(castlistWhere);
        }

        //性別絞り込み
        if(genderList != null && genderList.size() > 0) {
            for(int i = 0;i < genderList.size();i++) {
                if (i == 0) {
                    //sql += "AND ( m.gender = '" + genderList.get(i) +"' ";
                    sql += "AND ( m.gender = :gender_" + i + " ";
                } else {
                    //sql += "OR m.gender = '" + genderList.get(i) +"' ";
                    sql += "OR m.gender = :gender_" + i + " ";
                }
            }
            sql += ") ";
        }

        if(prefectureIdList.size() > 0){
            for(int i = 0;i < prefectureIdList.size();i++){
                if(i == 0){
                    sql += "AND (m.current_prefectures_id = " + prefectureIdList.get(i);
                }else{
                    sql += " OR m.current_prefectures_id = " + prefectureIdList.get(i);
                }
            }
            sql += ") ";
        }

        if(whereList.size() > 0){
            for(int i = 0;i < whereList.size();i++){
                if(i == 0){
                    sql += "AND (" + whereList.get(i);
                }else{
                    sql += "AND " + whereList.get(i);
                }
            }
            sql += ") ";
        }

        sql += "ORDER BY " + sortColumn + " " + order;
        if (!"u.created".equals(sortColumn)) {
            sql += ", u.created desc ";
        }


        if (startLimit > -1 && endLimit > -1){
            sql += " LIMIT :startLimit, :endLimit ";
        }

        return sql;
    }

    /**
     * 条件パラメータ取得
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter(
            int minAge,
            int maxAge,
            int minHeight,
            int maxHeight,
            List<String> genderList,
            String agencyCode,
            Long tagId,
            int startLimit,
            int endLimit) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        if (minHeight != 0) {
            builder.put("heightMin", minHeight);
        }

        if (maxHeight != 0) {
            builder.put("heightMax", maxHeight);
        }

        if (minAge != 0) {
            builder.put("ageMin", minAge);
        }

        if (maxAge != 0) {
            builder.put("ageMax", maxAge);
        }

        if (Objects.nonNull(genderList) && genderList.size() > 0) {
            for (int i = 0; i < genderList.size(); i++) {
                builder.put("gender_" + i, genderList.get(i));
            }
        }

        if (agencyCode != null) {
            builder.put("agencyCode", agencyCode);
        }

        if (tagId != null) {
            builder.put("tagId", tagId);
        }

        if (startLimit > -1 && endLimit > -1){
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }

        return builder.build();
    }


    /**
     * 条件パラメータ取得
     * 
     * @return
     */
    private ImmutableMap<String, Object> getPreLoginSearchParameter(
            ModelSearchParamDto modelSearchParam,
            String agencyCode,
            Long tagId,
            int startLimit,
            int endLimit,
            String subDomain) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        int minAge = Objects.isNull(modelSearchParam.getMinAge()) ? 0 : modelSearchParam.getMinAge();
        int maxAge = Objects.isNull(modelSearchParam.getMaxAge()) ? 0 : modelSearchParam.getMaxAge();
        int minHeight = Objects.isNull(modelSearchParam.getMinHeight()) ? 0 : modelSearchParam.getMinHeight();
        int maxHeight = Objects.isNull(modelSearchParam.getMaxHeight()) ? 0 : modelSearchParam.getMaxHeight();
        int minInstagramFollower = Objects.isNull(modelSearchParam.getMinInstagramFollower()) ? 0 : modelSearchParam.getMinInstagramFollower();
        int maxInstagramFollower = Objects.isNull(modelSearchParam.getMaxInstagramFollower()) ? 0 : modelSearchParam.getMaxInstagramFollower();
        int minTwitterFollower = Objects.isNull(modelSearchParam.getMinTwitterFollower()) ? 0 : modelSearchParam.getMinTwitterFollower();
        int maxTwitterFollower = Objects.isNull(modelSearchParam.getMaxTwitterFollower()) ? 0 : modelSearchParam.getMaxTwitterFollower();
        int minTiktokFollower = Objects.isNull(modelSearchParam.getMinTiktokFollower()) ? 0 : modelSearchParam.getMinTiktokFollower();
        int maxTiktokFollower = Objects.isNull(modelSearchParam.getMaxTiktokFollower()) ? 0 : modelSearchParam.getMaxTiktokFollower();
        int minYoutubeFollower = Objects.isNull(modelSearchParam.getMinYoutubeFollower()) ? 0 : modelSearchParam.getMinYoutubeFollower();
        int maxYoutubeFollower = Objects.isNull(modelSearchParam.getMaxYoutubeFollower()) ? 0 : modelSearchParam.getMaxYoutubeFollower();

        if (minHeight != 0) {
            builder.put("heightMin", minHeight);
        }

        if (maxHeight != 0) {
            builder.put("heightMax", maxHeight);
        }

        if (minAge != 0) {
            builder.put("ageMin", minAge);
        }

        if (maxAge != 0) {
            builder.put("ageMax", maxAge);
        }

        if (minInstagramFollower != 0) {
            builder.put("instagramFollowerMin", minInstagramFollower);
        }

        if (maxInstagramFollower != 0) {
            builder.put("instagramFollowerMax", maxInstagramFollower);
        }

        if (minTwitterFollower != 0) {
            builder.put("twitterFollowerMin", minTwitterFollower);
        }

        if (maxTwitterFollower != 0) {
            builder.put("twitterFollowerMax", maxTwitterFollower);
        }

        if (minTiktokFollower != 0) {
            builder.put("tiktokFollowerMin", minTiktokFollower);
        }

        if (maxTiktokFollower != 0) {
            builder.put("tiktokFollowerMax", maxTiktokFollower);
        }

        if (minYoutubeFollower != 0) {
            builder.put("youtubeFollowerMin", minYoutubeFollower);
        }

        if (maxYoutubeFollower != 0) {
            builder.put("youtubeFollowerMax", maxYoutubeFollower);
        }

        if (Objects.nonNull(modelSearchParam.getGenderList()) && modelSearchParam.getGenderList().size() > 0) {
            for (int i = 0; i < modelSearchParam.getGenderList().size(); i++) {
                builder.put("gender_" + i, modelSearchParam.getGenderList().get(i));
            }
        }

        if (agencyCode != null) {
            builder.put("agencyCode", agencyCode);
        }

        if (tagId != null) {
            builder.put("tagId", tagId);
        }

        if (startLimit > -1 && endLimit > -1) {
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }

        if (Objects.nonNull(modelSearchParam.getTags()) && modelSearchParam.getTags().size() > 0) {
            for (int i = 0; i < modelSearchParam.getTags().size(); i++) {
                builder.put("tagId" + String.valueOf(i), modelSearchParam.getTags().get(i));
            }
        }

        if (!StringUtils.isBlank(subDomain)) {
            builder.put("subDomain", subDomain);
        }

        if (!StringUtils.isBlank(modelSearchParam.getKeyword())) {
            String instagramSearchKeyword = Crypto.encrypt(modelSearchParam.getKeyword());
            builder.put("keyword", "%" + modelSearchParam.getKeyword() + "%");
            builder.put("instagramKeyword", "%" + instagramSearchKeyword + "%");
        }

        builder.put("secretKey", Crypto.SECRET_STRING);

        return builder.build();
    }


}
