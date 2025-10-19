package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.CastRecommendsDtoRepository;
import jp.cloudcasting.bijin.portal.dto.OfferRecommendListDto;
import jp.cloudcasting.bijin.portal.dto.CastRecommendsDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CastRecommendReponsitoryImpl implements CastRecommendsDtoRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;


    @Override
    public List<CastRecommendsDto> getCastRecommendListByJobIdAndStatus(long jobId, Integer status) {
        List<CastRecommendsDto> dtoList = jdbcTemplate.query(
                createSearchSql(status),
                getSearchParameter(jobId, status),
                (rs, rowNum1) -> {
                    return new CastRecommendsDto(
                            rs.getLong("status"),
                            rs.getLong("user_id"),
                            rs.getString("user_name"),
                            rs.getString("bms_image_hash1"),
                            rs.getString("productName"),
                            rs.getString("productImage"),
                            rs.getInt("seen_flag"),
                            rs.getString("profile_code")
                    );
                }
        );
        return dtoList;
    }

    @Override
    public Page<OfferRecommendListDto> getOfferRecommendList(Pageable pageable) {

        Integer count = jdbcTemplate.queryForObject(
                createSearchSqlAdminList(-1, -1, true).toString(),
                getParameter(-1, -1),
                Integer.class);

        List<OfferRecommendListDto> dtoList = jdbcTemplate.query(
                createSearchSqlAdminList((int) pageable.getOffset(), pageable.getPageSize(),false).toString(),
                getParameter((int) pageable.getOffset(), pageable.getPageSize()),
                (rs, rowNum1) -> {
                    return new OfferRecommendListDto(
                            rs.getLong("job_id"),
                            rs.getLong("model_id"),
                            rs.getString("profile_code"),
                            rs.getString("client_name"),
                            rs.getString("job_name"),
                            rs.getString("modelName"),
                            rs.getString("productionName"),
                            rs.getDate("create_date"),
                            rs.getInt("type_id"),
                            rs.getInt("recommend_level"),
                            rs.getByte("usage_corporate_abbreviation"),
                            rs.getString("corporate_abbreviation"),
                            rs.getInt("clientTypeId"),
                            rs.getString("reason_sending_proposal"),
                            rs.getString("detailed_reason")
                    );
                }
        );
        return new PageImpl(dtoList, pageable, count);
    }

    private String createSearchSql(Integer status) {
        String sql = "select cr.status\n" +
                ", m.user_id\n" +
                ", m.bms_image_hash1\n" +
                ", usl.name as productName\n" +
                ", cr.seen_flag\n" +
                ", c.icon as productImage \n" +
                ", us.name as user_name\n" +
                ", m.profile_code\n" +
                "from\n" +
                "    cast_recommend cr join model m \n" +
                "        on cr.model_id = m.user_id \n" +
                "    left join user usl \n" +
                "        on m.organizer_id = usl.id join client c \n" +
                "            on c.user_id = usl.id \n" +
                "    inner join user us \n" +
                "            on m.user_id = us.id " +
                "where\n" +
                "    cr.job_id = :jobId \n";
        if (status != null) {
            sql += "    and cr.status = :status\n";
        }

        sql += "order by\n" +
                "    m.user_id asc\n";
        return sql;
    }

    private StringBuilder createSearchSqlAdminList(int startLimit, int endLimit,boolean isCount) {

        StringBuilder sql = new StringBuilder();
        StringBuilder sql_base = new StringBuilder("select " +
                "cr.job_id " +
                ",cr.model_id " +
                ",m.profile_code " +
                ",j.client_name " +
                ",j.job_name " +
                ",j.recommend_level " +
                ",u.name as modelName " +
                ",u.type_id " +
                ",usl.name as productionName " +
                ",cr.create_date " +
                ",c.usage_corporate_abbreviation " +
                ",c.corporate_abbreviation " +
                ",u2.type_id as clientTypeId " +
                ",cr.reason_sending_proposal " +
                ",cr.detailed_reason ");

        final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

        if(isCount){
            sql.append(SQL_SELECT_COUNT_BASE_START);
        }else {
            sql.append(sql_base);
        }
        StringBuilder sql_form_base = new StringBuilder(
                "from " +
                "cast_recommend cr join job j " +
                "on j.id = cr.job_id " +
                "join model m on m.user_id = cr.model_id " +
                "join user u on u.id = m.user_id " +
                "join client c2 on j.client_id = c2.user_id " +
                "join user u2 on u2.id = c2.user_id " +
                "join user usl on usl.id = m.organizer_id " +
                "join client c on c.user_id = j.client_id") ;
        sql.append(sql_form_base);

        if(!isCount){
            sql.append(" order by cr.job_id desc ");
        }

        if (startLimit > -1 && endLimit > -1) {
            sql.append(" LIMIT " + startLimit + ", " + endLimit + " ");
        }
        return sql;
    }

    private ImmutableMap<String, Object> getSearchParameterAdminList() {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        return builder.build();
    }

    private ImmutableMap<String, Object> getSearchParameter(
            long jobId,
            Integer status
    ) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (status != null)
            builder.put("status", status);
        builder.put("jobId", jobId);

        return builder.build();
    }

    private ImmutableMap<String, Object> getParameter(int startLimit, int endLimit) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (startLimit > -1 && endLimit > -1) {
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }
        return builder.build();
    }

}
