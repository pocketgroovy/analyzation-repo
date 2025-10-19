package jp.cloudcasting.bijin.common.repository.impl;

import java.util.List;
import java.util.Objects;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import jp.cloudcasting.bijin.common.repository.AgencyLightPagingRepository;
import jp.cloudcasting.bijin.portal.dto.AgencyLightDto;

@Repository
public class AgencyLightPagingRepositoryImpl implements AgencyLightPagingRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final String COUNT_SQL = "SELECT count(*) FROM agency a ";
    private static final String SELECT_SQL = "SELECT a.id, u2.id as user_id, a.code, a.name, a.created, CASE WHEN client_count IS NULL THEN 0 ELSE client_count END as client_count, CASE WHEN active_cast_count IS NULL THEN 0 ELSE active_cast_count END as active_cast_count, CASE WHEN inactive_cast_count IS NULL THEN 0 ELSE inactive_cast_count END as inactive_cast_count FROM agency a LEFT JOIN (SELECT c.agency_id, count(*) as client_count FROM client c INNER JOIN user u ON c.user_id = u.id WHERE u.user_status = 1 GROUP BY c.agency_id) uc ON a.id = uc.agency_id LEFT JOIN (SELECT m.agency_code, count(*) as active_cast_count FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status = 1 GROUP BY m.agency_code) au ON a.code = au.agency_code LEFT JOIN (SELECT m.agency_code, count(*) as inactive_cast_count FROM model m INNER JOIN user u ON m.user_id = u.id WHERE u.user_status <> 1 GROUP BY m.agency_code) iu ON a.code = iu.agency_code LEFT JOIN user u2 on a.user_id = u2.id ";

    @Override
    public Page<AgencyLightDto> getAgencyLightPage(
            final String sortColumn,
            final int pageNumber,
            final int pageSize,
            String searchColumn,
            String searchValue,
            String order
    ) {

        // pageable
        Pageable pageable = new PageRequest(pageNumber, pageSize);

        // count
        Integer count = jdbcTemplate.queryForObject(
                this.createCountSql(searchColumn),
                this.setCountParameter(searchColumn, searchValue),
                Integer.class);


        // select
        List<AgencyLightDto> agencies = jdbcTemplate.query(
                this.createSelectSql(searchColumn) + this.makeOrder(sortColumn, order) + " LIMIT :offset, :size ",
                this.setSelectParameter(searchColumn, searchValue, pageable),
                (rs, rowNum) -> {
                    return new AgencyLightDto(
                            rs.getLong("a.id"),
                            rs.getLong("user_id"),
                            rs.getString("a.code"),
                            rs.getString("a.name"),
                            rs.getInt("client_count"),
                            rs.getInt("active_cast_count"),
                            rs.getInt("inactive_cast_count"),
                            rs.getTimestamp("a.created")
                    );
                });

        return new PageImpl<>(agencies, pageable, count);
    }

    private String createCountSql(String searchColumn) {
        String sql = COUNT_SQL + " WHERE a.delete_flag = 0 ";
        if (Objects.nonNull(searchColumn)) {
            if (searchColumn.equals("agencyName")) {
                sql += " AND a.name LIKE :name ";
            } else if (searchColumn.equals("agencyCode")) {
                sql += " AND a.code LIKE :code ";
            } else if (searchColumn.equals("all")) {
                sql += " AND (a.name LIKE :name OR a.code LIKE :code) ";
            } else {
                // error
            }
        }
        return sql;
    }

    private ImmutableMap<String, Object> setCountParameter(String searchColumn, String searchValue) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (Objects.nonNull(searchColumn) && Objects.nonNull(searchValue)) {

            if (searchColumn.equals("agencyName")) {
                builder.put("name", "%" + searchValue + "%");
            } else if (searchColumn.equals("agencyCode")) {
                builder.put("code", "%" + searchValue + "%");
            } else if (searchColumn.equals("all")) {
                builder.put("name", "%" + searchValue + "%");
                builder.put("code", "%" + searchValue + "%");
            } else {
                // error
            }
        }

        return builder.build();
    }

    private String createSelectSql(String searchColumn) {
        String sql = SELECT_SQL + " WHERE a.delete_flag = 0 ";
        if (Objects.nonNull(searchColumn)) {
            if (searchColumn.equals("agencyName")) {
                sql += " AND a.name LIKE :name ";
            } else if (searchColumn.equals("agencyCode")) {
                sql += " AND a.code LIKE :code ";
            } else if (searchColumn.equals("all")) {
                sql += " AND (a.name LIKE :name OR a.code LIKE :code) ";
            } else {
                // error
            }
        }

        return sql;
    }

    private ImmutableMap<String, Object> setSelectParameter(String searchColumn, String searchValue, Pageable pageable) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (Objects.nonNull(searchColumn) && Objects.nonNull(searchValue)) {

            if (searchColumn.equals("agencyName")) {
                builder.put("name", "%" + searchValue + "%");
            } else if (searchColumn.equals("agencyCode")) {
                builder.put("code", "%" + searchValue + "%");
            } else if (searchColumn.equals("all")) {
                builder.put("name", "%" + searchValue + "%");
                builder.put("code", "%" + searchValue + "%");
            } else {
                // error
            }
        }

        // limit
        builder.put("offset", (int) pageable.getOffset());
        builder.put("size", pageable.getPageSize());

        return builder.build();
    }

    private String makeOrder(String sortColumn, String order) {

        if (Objects.isNull(order)) {
            order = "DESC";
        }

        String sort = "a.id";
        if (Objects.nonNull(sortColumn)) {
            switch (sortColumn) {
                case "agencyName":
                    sort = "a.name";
                    break;
                case "registerDateTime":
                    sort = "a.created";
                    break;
                default:
                    sort = "a.id";
                    break;
            }
        }

        String orderSql = " ORDER BY " + sort + " " + order;
        return orderSql;
    }
}
