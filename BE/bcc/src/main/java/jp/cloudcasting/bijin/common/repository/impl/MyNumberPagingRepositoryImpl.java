package jp.cloudcasting.bijin.common.repository.impl;

import java.util.List;
import java.util.Objects;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.portal.dto.MyNumberDto;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import jp.cloudcasting.bijin.common.entity.MyNumber;
import jp.cloudcasting.bijin.common.repository.MyNumberPagingRepository;

@Repository
public class MyNumberPagingRepositoryImpl implements MyNumberPagingRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final String COUNT_SQL = "SELECT count(*) FROM my_number ";
    private static final String SELECT_SQL = "SELECT id, profile_code, name, image1, image2, image3, image4, created from my_number ";

    @Override
    public Page<MyNumberDto> findMyNumberPage(
            final int pageNumber,
            final int pageSize,
            String searchColumn,
            String searchValue,
            final String sortColumn,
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
        List<MyNumberDto> agencies = jdbcTemplate.query(
                this.createSelectSql(searchColumn) + this.makeOrder(sortColumn, order) + " LIMIT :offset, :size ",
                this.setSelectParameter(searchColumn, searchValue, pageable),
                (rs, rowNum) -> {
                    return new MyNumberDto(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("profile_code"),
                            rs.getString("image1"),
                            rs.getString("image2"),
                            rs.getString("image3"),
                            rs.getString("image4"),
                            rs.getTimestamp("created")
                    );
                });

        return new PageImpl<>(agencies, pageable, count);
    }

    private String createCountSql(String searchColumn) {
        String sql = COUNT_SQL;
        if (Objects.nonNull(searchColumn)) {
            sql += " WHERE ";
            if (searchColumn.equals("profileCode")) {
                sql += " profile_code LIKE :profile_code ";
            } else if (searchColumn.equals("name")) {
                sql += " name LIKE :name ";
            } else {
                sql += " name LIKE :name ";
            }
        }
        return sql;
    }

    private ImmutableMap<String, Object> setCountParameter(String searchColumn, String searchValue) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (Objects.nonNull(searchColumn) && Objects.nonNull(searchValue)) {

            if (searchColumn.equals("profileCode")) {
                builder.put("profile_code", "%" + searchValue + "%");
            } else if (searchColumn.equals("name")) {
                builder.put("name", "%" + searchValue + "%");
            } else {
                // error
            }
        }

        return builder.build();
    }

    private String createSelectSql(String searchColumn) {
        String sql = SELECT_SQL;
        if (Objects.nonNull(searchColumn)) {
            sql += " WHERE ";
            if (searchColumn.equals("profileCode")) {
                sql += " profile_code LIKE :profile_code ";
            } else if (searchColumn.equals("name")) {
                sql += " name LIKE :name ";
            } else {
                sql += " name LIKE :name ";
            }
        }
        return sql;
    }

    private ImmutableMap<String, Object> setSelectParameter(String searchColumn, String searchValue, Pageable pageable) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (Objects.nonNull(searchColumn) && Objects.nonNull(searchValue)) {

            if (searchColumn.equals("profileCode")) {
                builder.put("profile_code", "%" + searchValue + "%");
            } else if (searchColumn.equals("name")) {
                builder.put("name", "%" + searchValue + "%");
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

        String sort = "id";
        if (Objects.nonNull(sortColumn)) {
            switch (sortColumn) {
                case "name":
                    sort = "name";
                    break;
                case "created":
                    sort = "created";
                    break;
                default:
                    sort = "id";
                    break;
            }
        }

        String orderSql = " ORDER BY " + sort + " " + order;
        return orderSql;
    }
}
