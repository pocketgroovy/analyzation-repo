package jp.cloudcasting.bijin.common.repository.impl;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.ReportForAdminPagingRepository;
import jp.cloudcasting.bijin.portal.dto.ReportForAdminDto;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class ReportForAdminPagingRepositoryImpl implements ReportForAdminPagingRepository {

    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    CciProperties cciProperties;

    private static final int MAXIMUM_LENGTH_OF_JOB_ID_AFTER_VALIDATE = 13;

    // private static final String COUNT_SQL = "SELECT COUNT(*) FROM report r LEFT JOIN (SELECT s.id as subscriber_id, j.id AS job_id, j.job_name, cl.id AS client_id, cl.name AS client_name, ca.id AS cast_id, s.profile_code, ca.name AS cast_name FROM subscriber s INNER JOIN job j ON s.job_id = j.id INNER JOIN model m ON s.profile_code = m.profile_code INNER JOIN user ca ON m.user_id = ca.id INNER JOIN user cl ON j.client_id = cl.id) sbr on r.subscriber_id = sbr.subscriber_id LEFT JOIN (SELECT o.id as offer_id, j.id AS job_id, j.job_name, cl.id AS client_id, cl.name AS client_name, ca.id AS cast_id, m.profile_code, ca.name AS cast_name FROM offer o INNER JOIN model m ON o.receiver_id = m.user_id INNER JOIN job j ON o.job_id = j.id INNER JOIN user cl ON j.client_id = cl.id INNER JOIN user ca on m.user_id = ca.id) ofr on r.offer_id = ofr.offer_id ";
//    private static final String SELECT_SQL = "SELECT r.id, r.subscriber_id, r.offer_id, r.status, r.review, r.operated_datetime, r.evaluation, r.reporter_type, r.version, r.register_datetime, r.violation_type, r.violation_detail, CASE WHEN sbr.job_id IS NULL THEN ofr.job_id ELSE sbr.job_id END AS job_id, CASE WHEN sbr.job_type IS NULL THEN ofr.job_type ELSE sbr.job_type END AS job_type, CASE WHEN sbr.job_name IS NULL THEN ofr.job_name ELSE sbr.job_name END AS job_name, CASE WHEN sbr.client_id IS NULL THEN ofr.client_id ELSE sbr.client_id END AS client_id, CASE WHEN sbr.client_name IS NULL THEN ofr.client_name ELSE sbr.client_name END AS client_name, CASE WHEN sbr.cast_id IS NULL THEN ofr.cast_id ELSE sbr.cast_id END AS cast_id, CASE WHEN sbr.profile_code IS NULL THEN ofr.profile_code ELSE sbr.profile_code END AS profile_code, CASE WHEN sbr.cast_name IS NULL THEN ofr.cast_name ELSE sbr.cast_name END AS cast_name, CASE WHEN sbr.client_type_id IS NULL THEN ofr.client_type_id ELSE sbr.client_type_id END AS client_type_id FROM report r LEFT JOIN (SELECT s.id as subscriber_id, j.id AS job_id, j.job_type, j.job_name, cl.id AS client_id, cl.name AS client_name, ca.id AS cast_id, s.profile_code, ca.name AS cast_name, cl.type_id AS client_type_id FROM subscriber s INNER JOIN job j ON s.job_id = j.id INNER JOIN model m ON s.profile_code = m.profile_code INNER JOIN user ca ON m.user_id = ca.id INNER JOIN user cl ON j.client_id = cl.id) sbr on r.subscriber_id = sbr.subscriber_id LEFT JOIN (SELECT o.id as offer_id, j.id AS job_id, j.job_type, j.job_name, cl.id AS client_id, cl.name AS client_name, ca.id AS cast_id, m.profile_code, ca.name AS cast_name, cl.type_id AS client_type_id FROM offer o INNER JOIN model m ON o.receiver_id = m.user_id INNER JOIN job j ON o.job_id = j.id INNER JOIN user cl ON j.client_id = cl.id INNER JOIN user ca on m.user_id = ca.id) ofr on r.offer_id = ofr.offer_id ";
//     private static final String BASE_WHERE = " WHERE r.reporter_type = 2 AND (r.subscriber_id IS NOT NULL OR r.offer_id IS NOT NULL) ";
    private static final String COUNT_SQL = "SELECT COUNT(*) FROM ( ";
    private static final String SELECT_SQL = "SELECT * FROM ( ";
    private static final String SELECT_SUBSCRIBER_SQL = 
      "(SELECT " +
        "r.id, " +
        "r.subscriber_id, " +
        "r.offer_id, " +
        "r.status, " +
        "r.review, " +
        "r.operated_datetime, " +
        "r.evaluation, " +
        "r.reporter_type, " +
        "r.version, " +
        "r.register_datetime, " +
        "r.violation_type, " +
        "r.violation_detail, " +
        "j.id AS job_id, " +
        "j.job_type, " +
        "j.job_name, " +
        "cl.id AS client_id, " +
        "cl.name AS client_name, " +
        "ca.id AS cast_id, " +
        "m.profile_code, " +
        "ca.name AS cast_name, " +
        "cl.type_id AS client_type_id," +
        "j.work_start_datetime AS workStartDatetime " +
      "FROM " +
        "report r " +
          "INNER JOIN subscriber s ON s.id = r.subscriber_id " +
          "INNER JOIN job j ON j.id = s.job_id " +
          "INNER JOIN model m ON m.profile_code = s.profile_code " +
          "INNER JOIN user ca ON m.user_id = ca.id " +
          "INNER JOIN user cl ON j.client_id = cl.id " +
      "WHERE r.reporter_type = 2) "
    ;
    private static final String UNION = "UNION ";
    private static final String SELECT_OFFER_SQL = 
      "(SELECT " +
        "r.id, " +
        "r.subscriber_id, " +
        "r.offer_id, " +
        "r.status, " +
        "r.review, " +
        "r.operated_datetime, " +
        "r.evaluation, " +
        "r.reporter_type, " +
        "r.version, " +
        "r.register_datetime, " +
        "r.violation_type, " +
        "r.violation_detail, " +
        "j.id AS job_id, " +
        "j.job_type, " +
        "j.job_name, " +
        "cl.id AS client_id, " +
        "cl.name AS client_name, " +
        "ca.id AS cast_id, " +
        "m.profile_code, " +
        "ca.name AS cast_name, " +
        "cl.type_id AS client_type_id," +
        "j.work_start_datetime AS workStartDatetime " +
      "FROM " +
        "report r " +
          "INNER JOIN offer o ON o.id = r.offer_id " +
          "INNER JOIN job j ON j.id = o.job_id " +
          "INNER JOIN model m ON m.user_id = o.receiver_id " +
          "INNER JOIN user ca ON m.user_id = ca.id " +
          "INNER JOIN user cl ON j.client_id = cl.id " +
      "WHERE r.reporter_type = 2) "
    ;
    private static final String AS_TABLE = ") AS ui ";


    @Override
    public Page<ReportForAdminDto> getReports(
            final int pageNumber,
            final int pageSize,
            final boolean jobName,
            final boolean profileCode,
            final boolean jobId,
            final boolean clientId,
            final String searchValue,
            final String sortColumn,
            String order
    ) {
        Integer searchValueRemoveZero = null;

        // pageable
        Pageable pageable = new PageRequest(pageNumber, pageSize);

        if (jobId && searchValue.length() == MAXIMUM_LENGTH_OF_JOB_ID_AFTER_VALIDATE) {
            searchValueRemoveZero = Integer.parseInt(searchValue);
        }

        // count
        Integer count = jdbcTemplate.queryForObject(
                this.createCountSql(jobName, profileCode, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue)),
                this.setCountParameter(jobName, profileCode, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue)),
                Integer.class);


        // select
        List<ReportForAdminDto> reports = jdbcTemplate.query(
                this.createSelectSql(jobName, profileCode, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue)) + this.makeOrder(sortColumn, order) + " LIMIT :offset, :size ",
                this.setSelectParameter(jobName, profileCode, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue), pageable),
                (rs, rowNum) -> {
                    return new ReportForAdminDto(
                            rs.getLong("id"),
                            rs.getLong("subscriber_id"),
                            rs.getLong("offer_id"),
                            rs.getByte("status"),
                            rs.getString("review"),
                            rs.getDate("operated_datetime"),
                            rs.getByte("evaluation"),
                            rs.getByte("reporter_type"),
                            rs.getLong("version"),
                            rs.getTimestamp("register_datetime"),
                            rs.getString("violation_type"),
                            rs.getString("violation_detail"),
                            rs.getLong("job_id"),
                            rs.getByte("job_type"),
                            rs.getString("job_name"),
                            rs.getLong("client_id"),
                            rs.getString("client_name"),
                            rs.getLong("cast_id"),
                            rs.getString("profile_code"),
                            rs.getString("cast_name"),
                            rs.getByte("client_type_id"),
                            cciProperties.isStartCCInvoice(rs.getTimestamp("workStartDatetime"))
                    );
                });

        return new PageImpl<>(reports, pageable, count);
    }

    /**
     * If jobId is true then check searchValue
     * @param isJobIdSelected job id true or false
     * @param searchValueRemoveZero searchValue removed the zero
     * @param searchValue search value
     * @return search value
     */
    private String getSearchValueIfJobIdIsTrue(boolean isJobIdSelected, Integer searchValueRemoveZero, String searchValue) {
        if (isJobIdSelected) {
            if (searchValueRemoveZero == null) {
                return null;
            }
            return searchValueRemoveZero.toString();
        }
        return searchValue;
    }

    private String createCountSql(final boolean jobName, final boolean profileCode, final boolean jobId, final boolean clientId, String searchValue) {
        String sql = COUNT_SQL + SELECT_SUBSCRIBER_SQL + UNION + SELECT_OFFER_SQL + AS_TABLE;
        if (jobName) {
            sql += "WHERE ui.job_name LIKE :jobName";
        } else if (profileCode) {
            sql += "WHERE ui.profile_code LIKE :profileCode";
        } else if (jobId && StringUtils.isNotBlank(searchValue)) {
            sql += "WHERE ui.job_id = :jobId";
        } else if (clientId) {
            sql += "WHERE ui.client_id = :clientId";
        } else {
            // error
        }
        return sql;
    }

    private ImmutableMap<String, Object> setCountParameter(final boolean jobName, final boolean profileCode, final boolean jobId, final boolean clientId, String searchValue) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (Objects.nonNull(searchValue)) {

            if (jobName) {
                builder.put("jobName", "%" + searchValue + "%");
            } else if (profileCode) {
                builder.put("profileCode", "%" + searchValue + "%");
            } else if (jobId) {
                builder.put("jobId", searchValue);
            } else if (clientId) {
                builder.put("clientId", searchValue);
            } else {
                // error
            }
        }

        return builder.build();
    }

    private String createSelectSql(final boolean jobName, final boolean profileCode, final boolean jobId, final boolean clientId, String searchValue) {
        String sql = SELECT_SQL + SELECT_SUBSCRIBER_SQL + UNION + SELECT_OFFER_SQL + AS_TABLE;
        if (jobName) {
            sql += "WHERE ui.job_name LIKE :jobName ";
        } else if (profileCode) {
            sql += "WHERE ui.profile_code LIKE :profileCode ";
        } else if (jobId && StringUtils.isNotBlank(searchValue)) {
            sql += "WHERE ui.job_id = :jobId ";
        } else if (clientId) {
            sql += "WHERE ui.client_id = :clientId ";
        } else {
            // error
        }
        return sql;
    }

    private ImmutableMap<String, Object> setSelectParameter(final boolean jobName, final boolean profileCode, final boolean jobId, final boolean clientId, String searchValue, Pageable pageable) {

        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();

        if (Objects.nonNull(searchValue)) {

            if (jobName) {
                builder.put("jobName", "%" + searchValue + "%");
            } else if (profileCode) {
                builder.put("profileCode", "%" + searchValue + "%");
            } else if (jobId && StringUtils.isNotBlank(searchValue)) {
                builder.put("jobId", searchValue);
            } else if (clientId) {
                builder.put("clientId", searchValue);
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

        String sort = "ui.id";
        if (Objects.nonNull(sortColumn)) {
            switch (sortColumn) {
                case "registerDatetime":
                    sort = "ui.register_datetime";
                    break;
                case "jobName":
                    sort = "ui.job_name";
                    break;
                case "operatedDatetime":
                    sort = "ui.operate_datetime";
                    break;
                case "evaluation":
                    sort = "ui.evaluation";
                    break;
                default:
                    sort = "ui.id";
                    break;
            }
        }

        String orderSql = " ORDER BY " + sort + " " + order;
        return orderSql;
    }
}
