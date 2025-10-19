package jp.cloudcasting.bijin.common.repository.dtoimpl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.repository.AffiliationDtoRepository;
import jp.cloudcasting.bijin.portal.dto.AffiliationDto;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AffiliationDtoRepositoryImpl implements AffiliationDtoRepository {


    // SELECT
	private static final String SQL_SELECT_BASE =
			"SELECT DISTINCT " +
					"CASE WHEN u.type_id = 3 THEN CONCAT('【P】', u.name) " +
					"     WHEN u.type_id = 8 THEN CONCAT('【A】', a.name) " +
					"END AS name, " +
					"CASE WHEN u.type_id = 3 THEN c.agency_code " +
					"     WHEN u.type_id = 8 THEN a.code " +
					"END AS agency_code, " +
					"u.id, " +
					"u.type_id "
			;

	// FROM
	private static final String SQL_FROM_BASE = 
			"FROM " +
					"user u " +
					"LEFT JOIN client c ON c.user_id = u.id " +
					"LEFT JOIN agency a ON a.user_id = u.id "
			;

	// WHERE
	private static final String SQL_WHERE_BASE = 
			"WHERE " +
					"((u.type_id = 3 AND u.user_status = 1) OR (u.type_id = 8 AND a.delete_flag = 0)) " +
                    "AND (c.agency_code IS NOT NULL OR a.code IS NOT NULL) "
            ;
            
    // ORDER BY
	private static final String SQL_ORDER_BY_BASE = 
            "ORDER BY " +
                    "u.created DESC "
            ;


    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<AffiliationDto> findAllAffiliation() {
        List<AffiliationDto> dtoList = jdbcTemplate.query(
            createSearchSql(),
            getSearchParameter(),
            (rs, rowNum1) -> {
                return new AffiliationDto (
                    rs.getString("name"),
                    rs.getString("agency_code"),
                    rs.getLong("u.id"),
                    rs.getByte("u.type_id")
                );
            }
        );
        return dtoList;
    }
    
    /**
     * 条件検索SQL作成
     * 
     * @return SQL
     */
    private String createSearchSql() {
        String sql = SQL_SELECT_BASE;
        sql += SQL_FROM_BASE;
        sql += SQL_WHERE_BASE;
        sql += SQL_ORDER_BY_BASE;
        return sql;
    }

    /**
     * 条件パラメータ取得
     * 
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter() {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        return builder.build();
    }
}
