package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseAgencyForSummaryRepository;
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
public class EnterpriseAgencyForSummaryRepositoryImpl implements EnterpriseAgencyForSummaryRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseAgencyForSummaryRepositoryImpl.class);
    private static final String SQL = "SELECT id, email, name, code AS agency_code, user_id AS client_id FROM agency WHERE delete_flag = 0";

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * プロダクションを取得
     * @return
     */
    @Override
    public List<EnterpriseSummaryDto> findAgencySummary() {

        LOGGER.info("=== find agency summary ===");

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
