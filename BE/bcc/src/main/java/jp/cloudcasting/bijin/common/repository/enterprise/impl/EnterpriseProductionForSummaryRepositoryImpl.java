package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseProductionForSummaryRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseSummaryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * エンタープライズ更新情報
 */
@Repository
public class EnterpriseProductionForSummaryRepositoryImpl implements EnterpriseProductionForSummaryRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseProductionForSummaryRepositoryImpl.class);
    private static final String SQL = "SELECT u.id AS id, u.email AS email, u.name AS name, c.agency_code AS agency_code, c.user_id AS client_id FROM client c INNER JOIN user u ON c.user_id = u.id WHERE u.user_status = 1 AND c.agency_code IS NOT NULL";

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * プロダクションを取得
     * @return
     */
    @Override
    public List<EnterpriseSummaryDto> findProductionSummary() {

        LOGGER.info("=== find production summary ===");

        List<EnterpriseSummaryDto> contents = jdbcTemplate.query(
                SQL,
                new MapSqlParameterSource(),
                (rs, rowNum) -> {
                    return new EnterpriseSummaryDto(
                            rs.getLong("id"),
                            rs.getString("email"),
                            rs.getString("name"),
                            rs.getString("agency_code"),
                            rs.getLong("client_id")
                    );
                }
        );

        return contents;
    }

}
