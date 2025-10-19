package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.JobSearchPagingRepository;
import jp.cloudcasting.bijin.common.repository.JobTemplatePagingRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.dto.JobTemplateLightDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Repository
public class JobTemplatePagingRepositoryImpl implements JobTemplatePagingRepository {

    private static final String SQL_SELECT_BASE =
            "SELECT " +
                    "jt.id, " + 
                    "jt.template_name, " + 
                    "jt.offer_type, " + 
                    "jt.special, " + 
                    "jt.order_num "
                    ;

    private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

    private static final String SQL_FROM_BASE =
            "FROM job_template jt " ;

    private static final String SQL_ORDER_BASE =
            "ORDER BY jt.special DESC, jt.order_num ASC " ;

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public Page<JobTemplateLightDto> getJobTemplatesPage(Pageable pageable) {
        Objects.requireNonNull(pageable);
        Integer count = jdbcTemplate.queryForObject(
                createJobTemplateSql(-1, -1, true),
        		getParameter(-1, -1),
                Integer.class);

            List<JobTemplateLightDto> list = jdbcTemplate.query(
                    createJobTemplateSql((int) pageable.getOffset(), pageable.getPageSize(), false),
            		getParameter((int) pageable.getOffset(), pageable.getPageSize()),
                    (rs, rowNum) -> {
                        return new JobTemplateLightDto(
                            rs.getLong("jt.id"),
                            rs.getString("jt.template_name"),
                            rs.getInt("jt.offer_type"),
                            rs.getBoolean("jt.special"),
                            rs.getInt("jt.order_num")
                            );
                    });
            return new PageImpl(list, pageable, count);
    }

    private String createJobTemplateSql(int startLimit, int endLimit, boolean isCount) {

        String sql = SQL_SELECT_BASE;

        if (isCount) {
            sql = SQL_SELECT_COUNT_BASE_START;
        }

        sql += SQL_FROM_BASE;

        if (!isCount) {
            sql += SQL_ORDER_BASE;
        }

        if (startLimit > -1 && endLimit > -1) {
            sql += " LIMIT " + startLimit + ", " + endLimit + " ";
        }

        return sql;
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
