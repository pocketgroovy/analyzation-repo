package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.AlliancePagingRepository;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.common.repository.OfferRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.dto.AllianceListDto;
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
public class AlliancePagingRepositoryImpl implements AlliancePagingRepository {

    private static final String SQL_SELECT_BASE = "SELECT " + "al.id, " + "al.name, " + "al.subdomain, " + "al.status, "
            + "al.created, " + "(SELECT IFNULL(COUNT(u.id),0) FROM user u WHERE u.alliance_id = al.id AND u.type_id = 1 AND user_status = 1) AS clientCount ";

    private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

    private static final String SQL_FROM_BASE = "FROM alliance al ";

    private static final String SQL_ORDER_BASE = "ORDER BY al.id DESC";

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    JobRepository jobRepository;

    @Autowired
    OfferRepository offerRepository;

    @Override
    public Page<AllianceListDto> getAlliancePage(Pageable pageable) {
        Objects.requireNonNull(pageable);
        Integer count = jdbcTemplate.queryForObject(createAllianceSql(-1, -1, true), getParameter(-1, -1),
                Integer.class);

        List<AllianceListDto> list = jdbcTemplate.query(
            createAllianceSql((int) pageable.getOffset(), pageable.getPageSize(), false),
            getParameter((int) pageable.getOffset(),pageable.getPageSize()),
            (rs, rowNum) -> {
                long allianceId = rs.getLong("al.id");
                // 対象アライアンスの累計募集案件数取得
                int jobCount = jobRepository.sumAllAllianceApplicationCount(allianceId) != null ? jobRepository.sumAllAllianceApplicationCount(allianceId) : 0;
                // 対象アライアンスの累計指名案件数取得
                int offerCount = offerRepository.sumAllAllianceDesignationCount(allianceId) != null ? offerRepository.sumAllAllianceDesignationCount(allianceId) : 0;
                int totalCount = jobCount + offerCount;

                return new AllianceListDto(allianceId, rs.getString("al.name"), rs.getString("al.subdomain"),
                        rs.getByte("al.status"), rs.getTimestamp("al.created"), rs.getInt("clientCount"),
                        totalCount);
            }
        );


        for(AllianceListDto dto : list){
            
        }

        return new PageImpl(list, pageable, count);
    }

    private String createAllianceSql(int startLimit, int endLimit, boolean isCount) {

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
