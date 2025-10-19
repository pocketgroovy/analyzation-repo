package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.repository.ProductionForCastListRepository;
import jp.cloudcasting.bijin.portal.dto.ProductionForCastListDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.thymeleaf.util.ListUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class ProductionForCastListRepositoryImpl implements ProductionForCastListRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final String BASE_SELECT_SQL = 
    "SELECT " +
        "u.name, " +
        "u.kana, " +
        "tc.description, " +
        "tc.castgenre_image, " +
        "tc.url_code, " +
        "tc.id "
    ;

    private static final String BASE_FROM_SQL = 
    "FROM user u " +
        "INNER JOIN genre_tag gt ON gt.user_id = u.id " +
        "INNER JOIN tag_castlist tc ON tc.tag_id = gt.id "
    ;

    private static final String BASE_WHERE_SQL = 
    "WHERE " +
        "u.type_id = 3 " +
        "AND tc.delete_flag = 0 " + 
        "AND tc.available = 1 " +
        "AND (tc.posting_start_date IS NULL OR tc.posting_start_date <= now()) " +
        "AND (tc.posting_end_date IS NULL OR tc.posting_end_date >= now()) "
    ;

    @Override
    public List<ProductionForCastListDto> getProductionForCastList(String q) {

        List<ProductionForCastListDto> dtoList = jdbcTemplate.query(
            createSearchSql(q),
            getSearchParameter(q),
            (rs, rowNum1) -> {
                return new ProductionForCastListDto(
                        rs.getString("u.name"),
                        rs.getString("u.kana"),
                        rs.getString("tc.description"),
                        rs.getString("tc.castgenre_image"),
                        rs.getString("tc.url_code"),
                        rs.getLong("tc.id")
                );
            });
            
        return dtoList;
    }

    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSql(final String q) {
        String sql = BASE_SELECT_SQL;
        sql += BASE_FROM_SQL;
        sql += BASE_WHERE_SQL;
        if(q != null && q != "") {
            sql += "AND ( u.name like :word OR u.kana like :word ) ";
        }
        sql += "ORDER BY u.kana ASC ";

        return sql;
    }

    /**
     * 条件パラメータ取得
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter(final String q) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        builder.put("word", "%" + q + "%");

        return builder.build();
    }

}
