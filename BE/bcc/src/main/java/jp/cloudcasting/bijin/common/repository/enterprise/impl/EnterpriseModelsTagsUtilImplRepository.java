package jp.cloudcasting.bijin.common.repository.enterprise.impl;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseModelsTagsUtilRepository;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseModelTagDto;

/**
 * エンタープライズ用タグ
 */
@Repository
public class EnterpriseModelsTagsUtilImplRepository implements EnterpriseModelsTagsUtilRepository {

    private String PROFILE_CODE_SQL = "SELECT DISTINCT profile_code FROM enterprise_models_tags WHERE tag_id IN (:tagIds)";
    private String USER_ID_SQL = "SELECT DISTINCT m.user_id, u.email, u.name, s.line_access_token FROM model m INNER JOIN user u ON m.user_id = u.id LEFT JOIN sns s ON m.user_id = s.model_id WHERE agency_code = :agencyCode AND profile_code IN (:profileCodes)";
    private String USER_ID_BY_AGENCY_CODE_SQL = "SELECT DISTINCT m.user_id, u.email, u.name, s.line_access_token FROM model m INNER JOIN user u ON m.user_id = u.id LEFT JOIN sns s ON m.user_id = s.model_id WHERE agency_code = :agencyCode";

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<String> getProfileCodesByTagIds(List<Integer> tagIds) {

        List<String> profileCodes = jdbcTemplate.query(
                PROFILE_CODE_SQL,
                new MapSqlParameterSource().addValue("tagIds", tagIds),
                (rs, rowNum) -> { return rs.getString("profile_code"); }
        );

        return profileCodes;
    }

    @Override
    public List<EnterpriseModelTagDto> getUserIdsByProfileCodes(String agencyCode, List<String> profileCodes) {

        List<EnterpriseModelTagDto> users = jdbcTemplate.query(
                USER_ID_SQL,
                new MapSqlParameterSource().addValue("agencyCode", agencyCode).addValue("profileCodes", profileCodes),
                (rs, rowNum) -> {
                    return new EnterpriseModelTagDto(
                            rs.getLong("m.user_id"),
                            rs.getString("u.email"),
                            rs.getString("u.name"),
                            rs.getString("s.line_access_token")
                    );
                }
        );

        return users;
    }

    @Override
    public List<EnterpriseModelTagDto> getUserIdsByAgencyCode(String agencyCode) {

        List<EnterpriseModelTagDto> users = jdbcTemplate.query(
                USER_ID_BY_AGENCY_CODE_SQL,
                new MapSqlParameterSource().addValue("agencyCode", agencyCode),
                (rs, rowNum) -> {
                    return new EnterpriseModelTagDto(
                            rs.getLong("m.user_id"),
                            rs.getString("u.email"),
                            rs.getString("u.name"),
                            rs.getString("s.line_access_token")
                    );
                }
        );

        return users;
    }
}
