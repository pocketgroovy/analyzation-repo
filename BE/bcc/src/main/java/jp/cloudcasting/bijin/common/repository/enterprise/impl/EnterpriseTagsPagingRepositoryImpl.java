package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import java.util.Objects;
import java.util.List;

import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.common.collect.ImmutableMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseTagsPagingRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseTagsDto;

/**
 * エンタープライズ用タグ
 */
@Repository
public class EnterpriseTagsPagingRepositoryImpl implements EnterpriseTagsPagingRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseTagsPagingRepositoryImpl.class);

    private static final String BASE_SELECT_SQL = "SELECT et.id, et.created_by, et.label, et.memo, et.created_at, et.updated_at, CASE models IS NULL WHEN 1 THEN 0 ELSE models END AS models from enterprise_tags et LEFT JOIN (SELECT tag_id, count(*) models FROM enterprise_models_tags GROUP BY tag_id) cnt on et.id = cnt.tag_id ";
    private static final String BASE_COUNT_SQL = "SELECT COUNT(*) FROM enterprise_tags ";

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * 指定user_idのタグを取得
     *
     * @param userId
     * @param query
     * @param pageable
     * @return
     */
    @Override
    public Page<EnterpriseTagsDto> findTagsByUserId(long userId, int offset, int size, String query, String order) {

        PageRequest pageRequest = new PageRequest(offset, size);

        LOGGER.info("Fetch tags");

        // get count
        Integer count = jdbcTemplate.queryForObject(
                BASE_COUNT_SQL + makeWhere(userId, query),
                makeCountParameter(userId, query),
                Integer.class
        );

        // get contents
        List<EnterpriseTagsDto> contents = jdbcTemplate.query(
                BASE_SELECT_SQL + makeWhere(userId, query) + makeOrder(order) + makeLimit((int) pageRequest.getOffset(), pageRequest.getPageSize()),
                makeSelectParameter(userId, (int) pageRequest.getOffset(), pageRequest.getPageSize(), query),
                (rs, rowNum) -> {
                    return new EnterpriseTagsDto(
                            rs.getInt("id"),
                            rs.getLong("created_by"),
                            rs.getString("label"),
                            rs.getString("memo"),
                            rs.getInt("models"),
                            rs.getTimestamp("created_at"),
                            rs.getTimestamp("updated_at")
                    );
                }
        );

        return new PageImpl<>(contents, pageRequest, count);
    }


    private String makeWhere(long userId, String query) {

        String where = "WHERE created_by = :userId ";
        if (Objects.nonNull(query) && !query.equals("")) {
            where += "AND label like :query ";
        }

        return where;
    }

    private String makeOrder(String order) {

        String orderBy = null;
        if (Objects.nonNull(order)) {
            orderBy = "ORDER BY " + order + " DESC ";
        }

        return orderBy;
    }

    private String makeLimit(int offset, int size) {
        String limit = "LIMIT :offset, :size ";
        return limit;
    }

    private ImmutableMap<String, Object> makeCountParameter(long userId, String query) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        builder.put("userId", userId);

        if (Objects.nonNull(query) && !query.equals("")) {
            builder.put("query", "%" + query + "%");
        }

        return builder.build();
    }

    private ImmutableMap<String, Object> makeSelectParameter(long userId, int offset, int size, String query) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        builder.put("userId", userId);

        if (Objects.nonNull(query) && !query.equals("")) {
            builder.put("query", "%" + query + "%");
        }

        builder.put("offset", offset);
        builder.put("size", size);

        return builder.build();
    }

}
