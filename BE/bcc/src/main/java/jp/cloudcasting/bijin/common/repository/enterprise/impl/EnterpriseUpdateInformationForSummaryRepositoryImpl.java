package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import java.util.List;
import java.util.Objects;
import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseUpdateInformation;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseUpdateInformationForSummaryRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseUpdateInformationDto;
import jp.cloudcasting.bijin.portal.helper.enterprise.EnterpriseUpdateInformationHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;

/**
 * エンタープライズ更新情報
 */
@Repository
public class EnterpriseUpdateInformationForSummaryRepositoryImpl implements EnterpriseUpdateInformationForSummaryRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(EnterpriseUpdateInformationForSummaryRepositoryImpl.class);

    private static final String BASE_COUNT = "SELECT COUNT(*) FROM enterprise_update_information ";

    @Autowired
    EnterpriseUpdateInformationHelper enterpriseUpdateInformationHelper;

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<EnterpriseUpdateInformationDto> findSubscriberCompleteSettlement(List<Long> productionIds, String criteriaDate) {
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.COMPLETE_SETTLEMENT_SUBSCRIBER_SQL,
                new MapSqlParameterSource().addValue("productionIds", productionIds).addValue("criteriaDate", criteriaDate),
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
        return contents;
    }

    @Override
    public List<EnterpriseUpdateInformationDto> findOfferCompleteSettlement(List<Long> productionIds, String criteriaDate) {
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.COMPLETE_SETTLEMENT_OFFER_SQL,
                new MapSqlParameterSource().addValue("productionIds", productionIds).addValue("criteriaDate", criteriaDate),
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
        return contents;
    }

    @Override
    public List<EnterpriseUpdateInformationDto> findSubscriberMessage(List<Long> productionIds, String criteriaDate) {
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.HAS_MESSAGE_SUBSCRIBER,
                new MapSqlParameterSource().addValue("productionIds", productionIds).addValue("criteriaDate", criteriaDate),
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
        return contents;
    }

    @Override
    public List<EnterpriseUpdateInformationDto> findOfferMessage(List<Long> productionIds, String criteriaDate) {
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.HAS_MESSAGE_OFFER,
                new MapSqlParameterSource().addValue("productionIds", productionIds).addValue("criteriaDate", criteriaDate),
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
        return contents;
    }

    @Override
    public List<EnterpriseUpdateInformationDto> findOfferToCastInEnterprise(List<Long> productionIds, String criteriaDate, String criteriaEndDate) {
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.HAS_OFFER,
                new MapSqlParameterSource().addValue("productionIds", productionIds).addValue("criteriaDate", criteriaDate).addValue("criteriaEndDate", criteriaEndDate),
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
        return contents;
    }

    @Override
    public List<EnterpriseUpdateInformationDto> findApprovalSubscriber(List<Long> clientIds, String criteriaDate) {
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.APPROVAL_SUBSCRIBER,
                new MapSqlParameterSource().addValue("clientIds", clientIds).addValue("criteriaDate", criteriaDate),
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
        return contents;
    }

    @Override
    public List<EnterpriseUpdateInformationDto> findApprovalOffer(List<Long> clientIds, String criteriaDate) {

        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.APPROVAL_OFFER,
                new MapSqlParameterSource().addValue("clientIds", clientIds).addValue("criteriaDate", criteriaDate),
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
        return contents;
    }

    @Override
    public List<EnterpriseUpdateInformationDto> findCastMessage(List<String> agencyCodes, String criteriaDate) {
        List<EnterpriseUpdateInformationDto> contents = jdbcTemplate.query(
                EnterpriseUpdateInformationHelper.HAS_CAST_MESSAGE,
                new MapSqlParameterSource().addValue("agencyCodes", agencyCodes).addValue("criteriaDate", criteriaDate),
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
        return contents;
    }

    @Override
    public boolean existsSummary(EnterpriseUpdateInformationDto summary) {

        Integer count = jdbcTemplate.queryForObject(
                makeCountSql(summary),
                makeParameters(summary),
                Integer.class);

        return count > 0 ? true : false;
    }

    private String makeCountSql(EnterpriseUpdateInformationDto summary) {

        String where = "";

        if (Objects.nonNull(summary.getCreatedAt())) {
            if (!where.equals("")) {
                where += "AND ";
            }
            where += "created_at = :createdAt ";
        }

        if (Objects.nonNull(summary.getAgencyCode())) {
            if (!where.equals("")) {
                where += "AND ";
            }
            where += "agency_code = :agencyCode ";
        }

        if (!where.equals("")) {
            where += "AND ";
        }
        where += "type = :type ";

        if (Objects.nonNull(summary.getObjectId())) {
            if (!where.equals("")) {
                where += "AND ";
            }
            where += "object_id = :objectId ";
        }

        if (Objects.nonNull(summary.getUserName())) {
            if (!where.equals("")) {
                where += "AND ";
            }
            where += "user_name = :userName ";
        }

        if (Objects.nonNull(summary.getJobName())) {
            if (!where.equals("")) {
                where += "AND ";
            }
            where += "job_name = :jobName ";
        }

        if (!where.equals("")) {
            where = "WHERE " + where;
        }

        return BASE_COUNT + where;
    }

    private SqlParameterSource makeParameters(EnterpriseUpdateInformationDto summary) {

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        if (Objects.nonNull(summary.getAgencyCode())) {
            parameters.addValue("agencyCode", summary.getAgencyCode());
        }

        if (Objects.nonNull(summary.getCreatedAt())) {
            parameters.addValue("createdAt", summary.getCreatedAt());
        }

        parameters.addValue("type", summary.getType());

        if (Objects.nonNull(summary.getObjectId())) {
            parameters.addValue("objectId", summary.getObjectId());
        }

        if (Objects.nonNull(summary.getUserName())) {
            parameters.addValue("userName", summary.getUserName());
        }

        if (Objects.nonNull(summary.getJobName())) {
            parameters.addValue("jobName", summary.getJobName());
        }

        SqlParameterSource sqlParameterSource = parameters;

        return sqlParameterSource;
    }

}
