package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseUpdateInformationPagingRepository;
import jp.cloudcasting.bijin.portal.helper.enterprise.EnterpriseUpdateInformationHelper;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseUpdateInformationDto;


/**
 * エンタープライズ更新情報
 */
@Repository
public class EnterpriseUpdateInformationPagingRepositoryImpl implements EnterpriseUpdateInformationPagingRepository {

    @Autowired
    EnterpriseUpdateInformationHelper enterpriseUpdateInformationHelper;

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseUpdateInformationPagingRepositoryImpl.class);
    private static final String BASE_SELECT_SQL = "SELECT * FROM enterprise_update_information WHERE agency_code = :agencyCode ";
    private static final String BASE_COUNT_SQL = "SELECT COUNT(*) FROM enterprise_update_information WHERE agency_code = :agencyCode ";

    /**
     * 指定user_idのタグを取得
     *
     * @param userId
     * @param query
     * @param pageable
     * @return
     */
    @Override
    public Page<EnterpriseUpdateInformationDto> findUpdateInformation(String agencyCode, int offset, int size) {

        LOGGER.info("Fetch update information");
        LOGGER.info("agencyCode: " + agencyCode);
        LOGGER.info("offset: " + offset);
        LOGGER.info("size: " + size);

        // get count
        Integer count = jdbcTemplate.queryForObject(
                BASE_COUNT_SQL,
                new MapSqlParameterSource().addValue("agencyCode", agencyCode),
                Integer.class
        );

        // get contents
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                BASE_SELECT_SQL + makeOrder() + makeLimit(offset, size),
                makeSelectParameter(agencyCode, offset, size),
                (rs, rowNum) -> {
                    return new EnterpriseUpdateInformationDto(
                            rs.getLong("object_id"),
                            rs.getByte("type"),
                            rs.getString("user_name"),
                            rs.getString("job_name"),
                            rs.getString("agency_code"),
                            rs.getTimestamp("created_at")
                    );
                }
        );

        // pageable生成
        PageRequest pageRequest = new PageRequest(offset, size);

        return new PageImpl<>(contents, pageRequest, count);
    }

    private String makeOrder() {
        String orderBy = "ORDER BY created_at DESC ";
        return orderBy;
    }

    private String makeLimit(int offset, int size) {
        String limit = "LIMIT :offset, :size ";
        return limit;
    }

    private SqlParameterSource makeSelectParameter(String agencyCode, int offset, int size) {

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        if (Objects.nonNull(agencyCode)) {
            parameters.addValue("agencyCode", agencyCode);
        }
        parameters.addValue("offset", offset);
        parameters.addValue("size" ,size);

        SqlParameterSource sqlParameterSource = parameters;

        return sqlParameterSource;
    }

}
