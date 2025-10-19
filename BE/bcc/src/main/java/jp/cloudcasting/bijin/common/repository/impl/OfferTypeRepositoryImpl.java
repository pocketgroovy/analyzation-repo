package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.OfferTypeRepository;
import jp.cloudcasting.bijin.portal.dto.OfferTypeDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class OfferTypeRepositoryImpl implements OfferTypeRepository {

    private static final String SQL_SELECT_BASE =
            "SELECT " +
                    "ot.id, " +
                    "ot.label, " +
                    "ot.value, " +
                    "ot.description, " +
                    "ot.tag_name, " +
                    "ot.order_num, " +
                    "ot.status "

            ;

    private static final String SQL_SELECT_COUNT_BASE_START = "SELECT COUNT(*) ";

    private static final String SQL_FROM_BASE =
            "FROM offer_type ot " ;

    private static final String SQL_ORDER_BASE =
            "ORDER BY ot.order_num ASC " ;

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public Page<OfferTypeDto> getOfferTypePage(Pageable pageable) {
        Objects.requireNonNull(pageable);
        Integer count = jdbcTemplate.queryForObject(
                createOfferTypeSql(-1, -1, true),
                getParameter(-1, -1),
                Integer.class);

        List<OfferTypeDto> list = jdbcTemplate.query(
                createOfferTypeSql((int) pageable.getOffset(), pageable.getPageSize(), false),
                getParameter((int) pageable.getOffset(), pageable.getPageSize()),
                (rs, rowNum) -> {
                    return new OfferTypeDto(
                            rs.getLong("ot.id"),
                            rs.getString("ot.label"),
                            rs.getInt("ot.value"),
                            rs.getString("ot.description"),
                            rs.getString("ot.tag_name"),
                            rs.getInt("ot.order_num"),
                            rs.getInt("ot.status")
                    );
                });
        return new PageImpl(list, pageable, count);
    }

    private String createOfferTypeSql(int startLimit, int endLimit, boolean isCount) {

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
