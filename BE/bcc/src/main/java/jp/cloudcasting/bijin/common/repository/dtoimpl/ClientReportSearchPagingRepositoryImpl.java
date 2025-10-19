package jp.cloudcasting.bijin.common.repository.dtoimpl;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.text.SimpleDateFormat;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.repository.ClientReportSearchPagingRepotory;
import jp.cloudcasting.bijin.common.repository.JobRepository;
import jp.cloudcasting.bijin.portal.dto.ClientReportSearchDto;
import jp.cloudcasting.bijin.portal.dto.JobDto;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;


@Repository
public class ClientReportSearchPagingRepositoryImpl implements ClientReportSearchPagingRepotory {
    @Autowired
    NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    JobRepository jobRepository;

    private static final int MAXIMUM_LENGTH_OF_JOB_ID_AFTER_VALIDATE = 13;

    @Override
    public Page<ClientReportSearchDto> findBySearchFilter(
            boolean jobName,
            boolean jobId,
            boolean clientId,
            String searchValue,
            Pageable pageable,
            String sortColumn,
            String order
    ){
        Integer searchValueRemoveZero = null;

        Objects.requireNonNull(pageable);

        if (jobId && searchValue.length() == MAXIMUM_LENGTH_OF_JOB_ID_AFTER_VALIDATE) {
            searchValueRemoveZero = Integer.parseInt(searchValue);
        }

        List<ClientReportSearchDto> dtoList = jdbcTemplate.query(
                createSearchSql(jobName, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue), (int) pageable.getOffset(), pageable.getPageSize(), false, sortColumn, order),
                getSearchParameter(jobName, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue), (int) pageable.getOffset(), pageable.getPageSize()),
                (rs, rowNum1) -> {
                        return new ClientReportSearchDto(
                                rs.getLong("order_id"),
                                rs.getLong("j.job_id"),
                                rs.getByte("j.job_type"),
                                rs.getString("j.job_name"),
                                rs.getString("company_name"),
                                rs.getByte("client_type_id"),
                                rs.getLong("client_id"),
                                rs.getInt("count"),
                                rs.getInt("cansel_report_count"),
                                rs.getInt("report_count"),
                                rs.getTimestamp("j.register_datetime")
                        );
                });

        Integer count = jdbcTemplate.queryForObject(
                createSearchSql(jobName, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue), -1, -1, true, sortColumn, order),
                getSearchParameter(jobName, jobId, clientId, getSearchValueIfJobIdIsTrue(jobId, searchValueRemoveZero, searchValue), -1, -1),
                Integer.class);

        return new PageImpl<>(dtoList, pageable, count);

    };

    @Override
    public List<ClientReportSearchDto> findByList(){
        // 今年の1/1を取得
        String limit = getThisYearFirstDay();
        List<ClientReportSearchDto> dtoList = jdbcTemplate.query(
                "SELECT "
                        + "j.id AS order_id, "
                        + "j.id AS job_id, "
                        + "j.job_type, "
                        + "j.job_name, "
                        + "c.user_id AS client_id, "
                        + "u.name AS company_name, "
                        + "u.type_id AS client_type_id, "
                        + "(SELECT COUNT(*) FROM subscriber s WHERE s.subscriber_status = 2 AND s.settlement_status = 1 AND s.job_id = j.id) + (SELECT COUNT(*) FROM offer o WHERE o.status = 10 AND o.job_id = j.id) AS count, "
                        + "(SELECT COUNT(r.id) FROM report r INNER JOIN subscriber s ON r.subscriber_id = s.id WHERE r.reporter_type = 1 AND r.status = 2 AND j.id = s.job_id) + (SELECT COUNT(r.id) FROM report r INNER JOIN offer o ON r.offer_id = o.id WHERE r.reporter_type = 1 AND r.status = 2 AND j.id = o.job_id) AS cansel_report_count, "
                        + "(SELECT COUNT(r.id) FROM report r INNER JOIN subscriber s ON r.subscriber_id = s.id WHERE r.reporter_type = 1 AND j.id = s.job_id) + (SELECT COUNT(r.id) FROM report r INNER JOIN offer o ON r.offer_id = o.id WHERE r.reporter_type = 1 AND j.id = o.job_id) AS report_count, "
                        + "j.register_datetime " +
                "FROM job j "
                        + "INNER JOIN client c ON c.user_id = j.client_id "
                        + "INNER JOIN user u ON u.id = c.user_id " +
                "WHERE j.approval_status = 2 AND (SELECT COUNT(*) FROM subscriber s WHERE s.subscriber_status = 2 AND s.settlement_status = 1 AND s.job_id = j.id) + (SELECT COUNT(*) FROM offer o WHERE o.status = 10 AND o.job_id = j.id) > 0 " +
                "ORDER BY order_id DESC",
                getStartLimit(limit),
                (rs, rowNum1) -> {
                    return new ClientReportSearchDto(
                        rs.getLong("order_id"),
                        rs.getLong("j.job_id"),
                        rs.getByte("j.job_type"),
                        rs.getString("j.job_name"),
                        rs.getString("company_name"),
                        rs.getByte("client_type_id"),
                        rs.getLong("client_id"),
                        rs.getInt("count"),
                        rs.getInt("cansel_report_count"),
                        rs.getInt("report_count"),
                        rs.getTimestamp("j.register_datetime")
                    );
                });
        return dtoList;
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

    /**
     * 条件検索SQL作成
     * @return SQL
     */
    private String createSearchSql(
            boolean jobName,
            boolean jobId,
            boolean clientId,
            String searchValue,
            int startLimit,
            int endLimit,
            boolean isCount,
            String sortColumn,
            String sortOrder
    ) {
        String sql="SELECT ";
        if(!isCount) {
            sql += " j.id AS order_id, "
                 + " j.id AS job_id, "
                 + " j.job_type, "
                 + " j.job_name, "
                 + " c.user_id AS client_id, "
                 + " u.name AS company_name, "
                 + " u.type_id AS client_type_id, "
                 + " (SELECT COUNT(*) FROM subscriber s WHERE s.subscriber_status = 2 AND s.settlement_status = 1 AND s.job_id = j.id) + (SELECT COUNT(*) FROM offer o WHERE o.status = 10 AND o.job_id = j.id) AS count, "
                 + " (SELECT COUNT(r.id) FROM report r INNER JOIN subscriber s ON r.subscriber_id = s.id WHERE r.reporter_type = 1 AND r.status = 2 AND j.id = s.job_id) + (SELECT COUNT(r.id) FROM report r INNER JOIN offer o ON r.offer_id = o.id WHERE r.reporter_type = 1 AND r.status = 2 AND j.id = o.job_id) AS cansel_report_count, "
                 + " (SELECT COUNT(r.id) FROM report r INNER JOIN subscriber s ON r.subscriber_id = s.id WHERE r.reporter_type = 1 AND j.id = s.job_id) + (SELECT COUNT(r.id) FROM report r INNER JOIN offer o ON r.offer_id = o.id WHERE r.reporter_type = 1 AND j.id = o.job_id) AS report_count, "
                 + " j.register_datetime "; 
        } else {
            sql += " COUNT(*) ";
        }
        //必要なテーブルをjoin
        //j : 決済テーブルに結びついている案件(募集、指名両方を含む)
        //c : 案件を募集(指名)したクライアント
        //uu: クライアントに結びついているユーザー
        sql += "FROM job j "
                + " INNER JOIN client c ON c.user_id = j.client_id "
                + " INNER JOIN user u ON u.id = c.user_id ";
        //WHERE条件作成
        //カード種別がdummyのものを除外、<>はnull(合否確定のもの)も除外されるためnullのものを取得する条件を追加
        String where = " j.approval_status = 2 AND (SELECT COUNT(*) FROM subscriber s WHERE s.subscriber_status = 2 AND s.settlement_status = 1 AND s.job_id = j.id) + (SELECT COUNT(*) FROM offer o WHERE o.status = 10 AND o.job_id = j.id) > 0 ";
        if(jobName) {
            where += " AND j.job_name LIKE :jobName";
        }
        if(jobId && StringUtils.isNotBlank(searchValue)) {
            where += " AND j.id=:jobId";
        }
        if(clientId) {
            where += " AND c.user_id=:clientId";
        }

        sql += " WHERE " + where;
        if (!isCount){
            //ソート条件作成
            String column = (sortColumn!=null) ? sortColumn : "j.id";
            String order = (sortOrder !=null) ? sortOrder : "DESC";
            switch(column) {
                case "registerDatetime":	//登録日時
                    column= " j.register_datetime ";
                    break;
                case "clientName":	//クライアント名
                    column=" u.name ";
                    break;
                case "count":	//成立人数
                    column= " (SELECT COUNT(*) FROM subscriber s WHERE s.subscriber_status = 2 AND s.settlement_status = 1 AND s.job_id = j.id) + (SELECT COUNT(*) FROM offer o WHERE o.status = 10 AND o.job_id = j.id) ";
                    break;
                case "canselReportCount":	//キャンセル報告
                    column=" (SELECT COUNT(r.id) FROM report r INNER JOIN subscriber s ON r.subscriber_id = s.id WHERE r.reporter_type = 1 AND r.status = 2 AND j.id = s.job_id) + (SELECT COUNT(r.id) FROM report r INNER JOIN offer o ON r.offer_id = o.id WHERE r.reporter_type = 1 AND r.status = 2 AND j.id = o.job_id) ";
                    break;
            }
            sql += " ORDER BY " + column + " " + order;
            sql += " LIMIT :startLimit, :endLimit ";
        }

        return sql;
    }

    /**
     * 条件検索パラメータ取得
     * @return
     */
    private ImmutableMap<String, Object> getSearchParameter(
            boolean jobName,
            boolean jobId,
            boolean clientId,
            String searchValue,
            int startLimit,
            int endLimit
    ) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
        if (jobName) {
            builder.put("jobName", "%" + searchValue + "%");
        }
        if (jobId && StringUtils.isNotBlank(searchValue)) {
            builder.put("jobId", Long.parseLong(searchValue));
        }
        if (clientId) {
            builder.put("clientId", Long.parseLong(searchValue));
        }
        if (startLimit > -1 && endLimit > -1){
            builder.put("startLimit", startLimit);
            builder.put("endLimit", endLimit);
        }
        return builder.build();
    }

    private ImmutableMap<String, Object> getStartLimit(String limit) {
        ImmutableMap.Builder<String, Object> builder = new ImmutableMap.Builder<>();
//        builder.put("limit", limit);
        return builder.build();
    }

    private String getThisYearFirstDay() {
        Calendar cal = Calendar.getInstance();
        cal.set(cal.get(Calendar.YEAR), Calendar.JANUARY, 1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        return sdf.format(cal.getTime());
    }
}
